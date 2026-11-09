from types import SimpleNamespace
from unittest.mock import Mock

import pytest

from agent_framework.scheduler.scheduler import Scheduler


@pytest.fixture
def scheduled_agent(monkeypatch):
    threads = Mock()
    timers = Mock()
    run = Mock()
    monkeypatch.setattr("agent_framework.scheduler.scheduler.threading.Thread", threads)
    monkeypatch.setattr("agent_framework.scheduler.scheduler.threading.Timer", timers)
    monkeypatch.setattr("agent_framework.scheduler.scheduler.agent_loop.run", run)

    scheduler = Scheduler()
    agent = SimpleNamespace(name="TestBot", interval=120)

    def run_worker():
        kwargs = threads.call_args.kwargs
        kwargs["target"](*kwargs["args"])

    def tick():
        args = timers.call_args.args
        args[1](*timers.call_args.kwargs["args"])

    yield SimpleNamespace(
        scheduler=scheduler,
        agent=agent,
        threads=threads,
        timers=timers,
        run=run,
        run_worker=run_worker,
        tick=tick,
    )
    scheduler.stop()


def test_scheduled_agent_runs_and_releases_lock(scheduled_agent):
    h = scheduled_agent
    h.scheduler.start([h.agent])

    h.threads.assert_called_once()
    h.threads.return_value.start.assert_called_once_with()
    h.timers.return_value.start.assert_called_once_with()
    assert h.timers.call_args.args[0] == h.agent.interval
    h.run.assert_not_called()

    h.run_worker()

    h.run.assert_called_once()
    assert h.run.call_args.args[0] is h.agent
    assert h.run.call_args.args[1]
    assert not h.scheduler.agent_locks[h.agent.name].locked()


def test_scheduled_agent_skips_overlapping_execution(scheduled_agent):
    h = scheduled_agent
    h.scheduler.start([h.agent])

    def attempt_overlap(agent, prompt):
        h.tick()
        assert h.threads.call_count == 1

    h.run.side_effect = attempt_overlap
    h.run_worker()

    assert h.timers.call_count == 2
    h.run.assert_called_once()

    h.run.side_effect = None
    h.tick()
    assert h.threads.call_count == 2
    h.run_worker()
    assert h.run.call_count == 2


def test_scheduled_agent_recovers_after_exception(scheduled_agent):
    h = scheduled_agent
    h.run.side_effect = [RuntimeError("agent failed"), None]
    h.scheduler.start([h.agent])

    with pytest.raises(RuntimeError, match="agent failed"):
        h.run_worker()

    assert not h.scheduler.agent_locks[h.agent.name].locked()
    h.tick()
    assert h.threads.call_count == 2
    h.run_worker()
    assert h.run.call_count == 2
    assert not h.scheduler.agent_locks[h.agent.name].locked()
