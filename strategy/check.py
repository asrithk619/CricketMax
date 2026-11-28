"""Smoke-test the running strategy API and fixed historical replay."""
import json
import sys
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.parse import urlencode

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
ROOT = Path(__file__).resolve().parents[1]


def api(path, payload=None):
    body = None if payload is None else json.dumps(payload).encode()
    request = Request(BASE + "/api/" + path, data=body, headers={"Content-Type": "application/json"})
    with urlopen(request, timeout=10) as response:
        return json.load(response)


def matchup(batter, bowler):
    return api("matchups?" + urlencode({"batter": batter, "bowler": bowler}))


def picks(state):
    return api("strategy/next-bowler", state)


pair = matchup("TM Head", "MA Starc")
assert (pair["ballsFaced"], pair["runs"], pair["dismissals"], pair["dotBallRate"]) == (2, 0, 1, 1)
assert matchup("No history", "MA Starc")["dotBallRate"] is None
states = json.loads((ROOT / "frontend/src/replay.json").read_text())["states"]
for state in states:
    eligible = {c["bowler"] for c in state["candidates"] if c["oversRemaining"] and c["bowler"] != state["previousBowler"]}
    ranked = picks(state)
    assert len(ranked) == min(3, len(eligible))
    assert all(c["bowler"] in eligible for c in ranked)
    rates = [c["economy"] if c["economy"] is not None else float("inf") for c in ranked]
    assert rates == sorted(rates)
assert picks(dict(states[0], candidates=[])) == []
assert isinstance(api("sessions"), list)
print(f"Passed two matchup checks, {len(states)} replay decisions, empty eligibility and the sessions route.")
