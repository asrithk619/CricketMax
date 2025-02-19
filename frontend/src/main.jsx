import React, {useEffect, useState} from 'react';
import {createRoot} from 'react-dom/client';
import replay from './replay.json';
import './style.css';

function useApi(url, body) {
  const [result, setResult] = useState({});
  useEffect(() => {
    if (!url) return;
    const ctrl = new AbortController();
    const options = body ? {method: 'POST', headers: {'Content-Type':'application/json'}, body} : {};
    fetch(url, {...options, signal: ctrl.signal}).then(async res => {
      if (!res.ok) throw new Error('Could not load data (' + res.status + ').');
      const data = await res.json();
      if (!ctrl.signal.aborted) setResult({url, body, data});
    }).catch(error => {
      if (!ctrl.signal.aborted) setResult({url, body, error: error.message});
    });
    return () => ctrl.abort();
  }, [url, body]);
  return result.url === url && result.body === body ? result : {};
}

function Matchup({batter, bowler}) {
  const {data, error} = useApi('/api/matchups?' + new URLSearchParams({batter, bowler}));
  return <section className="detail"><h2>{batter} vs {bowler}</h2>
    {error ? <p role="alert">{error}</p> : !data ? <p>Loading matchup…</p> :
      <><p>Head-to-head before the final</p><dl>{[
        ['Balls faced',data.ballsFaced],['Runs off bat',data.runs],['Dismissals',data.dismissals],
        ['Dot balls',data.dotBallRate == null ? '—' : (100*data.dotBallRate).toFixed(0)+'%']
      ].map(([label,v])=><div key={label}><dt>{label}</dt><dd>{v}</dd></div>)}</dl>
      <small>{data.legalBalls} legal balls in the dot-ball sample.</small></>}
  </section>;
}

function Decision({state}) {
  const {batter,over,previousBowler,candidates} = state;
  const {data,error} = useApi('/api/strategy/next-bowler', JSON.stringify({batter,over,previousBowler,candidates}));
  const [selected,setSelected] = useState(null);
  const [revealed, setRevealed] = useState(false);
  const bowler = selected ?? data?.[0]?.bowler;
  return <><section><h2>Who should bowl next?</h2><p>Ranked by historical economy in this phase.</p>
    <div className="options">{error ? <p role="alert">{error}</p> : !data ? <p>Loading bowlers…</p> : data.length === 0 ?
      <p>No eligible bowlers.</p> : data.map((p,i)=>
      <button className="pick" key={p.bowler} aria-pressed={bowler === p.bowler} onClick={()=>setSelected(p.bowler)}>
        <span>{i+1}</span><div><strong>{p.bowler}</strong><small>{p.reason}</small></div>
        <em>{p.oversRemaining} ov left</em></button>)}</div></section>
    {data && <section className="over-result">
      <button aria-expanded={revealed} onClick={()=>setRevealed(!revealed)}>
        {revealed ? 'Hide over result' : 'Reveal actual bowler and result'}
      </button>
      {revealed && <p><strong>{state.outcome.bowler}</strong> bowled over {over}.
        {' '}{state.outcome.runs} runs, {state.outcome.wickets} {state.outcome.wickets === 1 ? 'wicket' : 'wickets'}.
        {' '}{data.some(pick => pick.bowler === state.outcome.bowler)
          ? 'Among the recommended bowlers.' : 'Outside the recommendations.'}</p>}
    </section>}
    {bowler && <Matchup batter={batter} bowler={bowler}/>}</>;
}

function Replay() {
  const [index,setIndex] = useState(0);
  const s = replay.states[index];
  return <main><header>CricketMax <span>Match replay</span></header>
    <article><small>IPL FINAL · 26 MAY 2024</small>
    <h1>{replay.battingTeam}</h1><p>First innings against {replay.fieldingTeam}</p>
    <div className="score"><b>{s.runs}/{s.wickets}</b><div>Before over {s.over}<small>{s.over<=6?'Powerplay':s.over<=15?'Middle overs':'Death overs'}</small></div></div>
    <div className="crease"><div>On strike <strong>{s.batter}</strong></div><div>Last bowler <strong>{s.previousBowler ?? 'Innings start'}</strong></div></div></article>
    <nav aria-label="Replay controls"><button disabled={!index} onClick={()=>setIndex(index-1)}>← Previous over</button>
    <button disabled={index===replay.states.length-1} onClick={()=>setIndex(index+1)}>Next over →</button></nav>
    <Decision key={index} state={s}/></main>;
}

createRoot(document.getElementById('root')).render(<Replay/>);
