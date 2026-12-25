import assert from 'node:assert/strict';
import {active,bockRemaining,isBock,roundValue,delta,scores,sum,ranking,validate} from '../preview/scoring.mjs';
let checks=0;
function make(n){return {names:Array.from({length:n},(_,i)=>'P'+i),firstDealer:0,partnerOffset:3,rounds:[]};}
function add(g,type='NORMAL',trigger=false,losingSolo=false){const seats=active(g,g.rounds.length);const r={type,points:type==='ZERO'?0:3,winners:type==='ZERO'?[]:type==='SOLO'?losingSolo?seats.slice(1):seats.slice(0,1):seats.slice(0,2),bock:false,bockStart:trigger};validate(g,g.rounds.length,r);g.rounds.push(r);return r;}
for(const n of [4,5,6]){
 const g=make(n);add(g,'NORMAL',true);
 assert.equal(roundValue(g,0),3);assert.equal(bockRemaining(g),n);assert.equal(isBock(g,0),false);checks+=3;
 add(g);assert.equal(roundValue(g,1),6);assert.equal(bockRemaining(g),n-1);checks+=2;
 add(g,'SOLO');assert.equal(bockRemaining(g),n-1);assert.equal(roundValue(g,2),6);assert.equal(delta(g,2,active(g,2)[0]),18);checks+=3;
 for(let left=n-1;left>0;left--){add(g);assert.equal(roundValue(g,g.rounds.length-1),6);assert.equal(bockRemaining(g),left-1);checks+=2;}
 add(g);assert.equal(roundValue(g,g.rounds.length-1),3);checks++;
 assert.equal(scores(g).reduce((a,b)=>a+b),0);assert.equal(g.rounds.length,n+3);checks+=2;
 // Editing the trigger recalculates the entire following phase and ranking.
 const before=sum(g);g.rounds[0].bockStart=false;assert.equal(bockRemaining(g),0);assert.ok(sum(g)<before);assert.equal(roundValue(g,2),3);checks+=3;
 g.rounds[0].bockStart=true;
 // Editing Solo to Normal consumes an extra round, so the former last Bock ends.
 const formerlyLastBock=g.rounds.length-2;g.rounds[2]={...g.rounds[2],type:'NORMAL',winners:active(g,2).slice(0,2)};
 assert.equal(isBock(g,formerlyLastBock),false);checks++;
 const queued=make(n);add(queued,'NORMAL',true);add(queued,'SOLO',true,true);
 assert.equal(bockRemaining(queued),n*2);assert.equal(delta(queued,1,active(queued,1)[0]),-18);checks+=2;
 add(queued,'ZERO');assert.equal(bockRemaining(queued),n*2-1);assert.equal(roundValue(queued,2),0);checks+=2;
 queued.rounds.pop();assert.equal(bockRemaining(queued),n*2);checks++;
 const legacy=make(n);const r=add(legacy);r.bock=true;add(legacy);
 assert.equal(roundValue(legacy,0),6);assert.equal(roundValue(legacy,1),3);assert.equal(bockRemaining(legacy),0);checks+=3;
 const reload=JSON.parse(JSON.stringify(queued));assert.deepEqual(scores(reload),scores(queued));assert.deepEqual(ranking(reload),ranking(queued));checks+=2;
}
console.log(`Passed ${checks} Bock phase, solo extension, queue, edit, zero, undo and legacy checks.`);
