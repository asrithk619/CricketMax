"""Build the checked-in demo fixtures from the Cricsheet IPL JSON archive."""
import argparse
import csv
import json
import zipfile
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REPLAY_ID = "1426312"
FIELDING_TEAM = "Kolkata Knight Riders"
BOWLING_OPTIONS = ["MA Starc", "VG Arora", "Harshit Rana", "SP Narine", "AD Russell", "CV Varun"]
BOWLER_WICKETS = {"bowled", "caught", "caught and bowled", "lbw", "stumped", "hit wicket"}


def history(archive, cutoff):
    for name in sorted(archive.namelist()):
        if not name.endswith(".json"):
            continue
        match = json.loads(archive.read(name))
        info = match["info"]
        if not ("2024-01-01" <= info["dates"][0] < cutoff and FIELDING_TEAM in info["teams"]):
            continue
        for innings in match["innings"]:
            if innings["team"] == FIELDING_TEAM or innings.get("super_over"):
                continue
            for over in innings["overs"]:
                for index, ball in enumerate(over["deliveries"], 1):
                    extras = ball.get("extras", {})
                    runs = ball["runs"]
                    charged = runs["batter"] + extras.get("wides", 0) + extras.get("noballs", 0)
                    yield (Path(name).stem, over["over"] + 1, index, ball["batter"], ball["bowler"],
                           runs["batter"], charged, "wides" not in extras,
                           not ({"noballs", "wides"} & extras.keys()), runs["total"] == 0,
                           any(w["kind"] in BOWLER_WICKETS and w["player_out"] == ball["batter"]
                               for w in ball.get("wickets", [])))


def replay(match):
    used = Counter()
    runs = wickets = 0
    previous = None
    states = []
    innings = match["innings"][0]
    for over in innings["overs"]:
        balls = over["deliveries"]
        over_runs = sum(ball["runs"]["total"] for ball in balls)
        over_wickets = sum(len(ball.get("wickets", [])) for ball in balls)
        states.append(dict(outcome=dict(bowler=balls[0]["bowler"], runs=over_runs, wickets=over_wickets),
                           over=over["over"] + 1, runs=runs, wickets=wickets,
                           batter=balls[0]["batter"], previousBowler=previous,
                           candidates=[dict(bowler=b, oversRemaining=4-used[b]) for b in BOWLING_OPTIONS]))
        previous = balls[-1]["bowler"]
        used[previous] += 1
        runs += over_runs
        wickets += over_wickets
    return dict(battingTeam=innings["team"], fieldingTeam=FIELDING_TEAM,
                date=match["info"]["dates"][0], states=states)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("archive")
    args = parser.parse_args()
    with zipfile.ZipFile(args.archive) as archive:
        match = json.loads(archive.read(REPLAY_ID + ".json"))
        with (ROOT / "strategy/deliveries.csv").open("w", newline="") as f:
            writer = csv.writer(f, lineterminator="\n")
            writer.writerows(history(archive, match["info"]["dates"][0]))
        (ROOT / "frontend/src/replay.json").write_text(json.dumps(replay(match), indent=2) + "\n")
