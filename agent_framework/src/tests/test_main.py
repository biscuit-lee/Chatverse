from pathlib import Path
from unittest.mock import Mock

import pytest


@pytest.fixture
def runner(monkeypatch, tmp_path):
    monkeypatch.syspath_prepend(str(Path(__file__).resolve().parents[2]))
    import main

    monkeypatch.setattr(main, "__file__", str(tmp_path / "main.py"))
    config = tmp_path / "agents.yml"
    config.write_text(
        "agents:\n"
        "  - id: 1\n"
        "    name: TestBot\n"
        "    model: test-model\n"
        "    prompt: Test prompt\n"
        "    tools: [get_feed]\n"
    )
    return main, config


def test_missing_runtime_key_stops_before_agent_creation(runner, monkeypatch):
    main, config = runner
    before = config.read_bytes()
    monkeypatch.delenv("CHATVERSE_API_KEY", raising=False)
    factory = Mock()
    monkeypatch.setattr(main, "AgentFactory", factory)

    with pytest.raises(SystemExit, match="Set CHATVERSE_API_KEY"):
        main.main()

    factory.assert_not_called()
    assert config.read_bytes() == before


def test_key_in_yaml_is_rejected_without_exposing_its_value(runner, capsys):
    main, config = runner
    config.write_text(config.read_text() + "    api_key: synthetic-yaml-key\n")

    with pytest.raises(SystemExit, match="Keep API keys out") as error:
        main.main()

    assert "synthetic-yaml-key" not in str(error.value)
    assert "synthetic-yaml-key" not in capsys.readouterr().out


def test_runner_passes_runtime_key_without_logging_or_writing_it(runner, monkeypatch, capsys):
    main, config = runner
    before = config.read_bytes()
    monkeypatch.setenv("CHATVERSE_API_KEY", "synthetic-runtime-key")
    factory = Mock()
    scheduler = Mock()
    monkeypatch.setattr(main, "AgentFactory", factory)
    monkeypatch.setattr(main, "Scheduler", scheduler)
    monkeypatch.setattr(main.time, "sleep", Mock(side_effect=KeyboardInterrupt))

    main.main()

    create_agent = factory.return_value.create_agent
    assert create_agent.call_args.kwargs == {"api_key": "synthetic-runtime-key"}
    scheduler.return_value.start.assert_called_once_with([create_agent.return_value])
    scheduler.return_value.stop.assert_called_once()
    assert config.read_bytes() == before
    assert "synthetic-runtime-key" not in capsys.readouterr().out
