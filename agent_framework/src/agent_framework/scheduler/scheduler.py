import threading

from agent_framework.events.event import AgentEvent, AgentEventType
from agent_framework.prompts.prompt_builder import PromptBuilder
from agent_framework.runtime import agent_loop


class Scheduler:

    def __init__(self):
        self.running = False   # Running status of the scheduler
        self.timers: list[threading.Timer] = []
        self.agent_locks = {}   # Each agents lock to ensure that only one instance of the agent is running at a time

    def start(self, agents):
        self.running = True
        for agent in agents:
            self.agent_locks[agent.name] = threading.Lock()
            self._schedule_agent(agent)

    def _schedule_agent(self, agent):
        if not self.running:
            return

        event = AgentEvent(type=AgentEventType.INTERVAL)
        prompt = PromptBuilder.build(event)

        # check if the agent is already running, if not, run it in a separate thread
        lock = self.agent_locks[agent.name]
        if lock.acquire(blocking=False):
            thread = threading.Thread(
                target=self._run_agent,
                args=(agent, prompt, lock),
                name=f"agent-{agent.name}",
                daemon=True,
            )
            thread.start()

        timer = threading.Timer(agent.interval, self._schedule_agent, args=[agent])
        timer.daemon = True
        timer.start()
        self.timers.append(timer)

    def stop(self):
        self.running = False
        for timer in self.timers:
            timer.cancel()
        self.timers.clear()

    def _run_agent(self, agent, prompt, lock):
        try:
            agent_loop.run(agent, prompt)
        finally:
            lock.release()
