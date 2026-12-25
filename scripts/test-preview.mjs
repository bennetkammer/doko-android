import assert from 'node:assert/strict';
import {ranking,active,dealer,delta,scores,sum,validate,types,solo} from '../preview/scoring.mjs';
let checks=0;
for(let n=4;n<=6;n++)for(let first=0;first<n;first++)for(let offset=1;offset<=5;offset++){
 const g={names:Array.from({length:n},(_,i)=>String(i)),firstDealer:first,partnerOffset:offset,rounds:[]};
 const turns=Array(n).fill(0);
 for(let r=0;r<n;r++){
  const seats=active(g,r);assert.equal(seats.length,4);checks++;
  seats.forEach(s=>turns[s]++);
  for(const type of types)for(const bock of [false,true]){
   const result={type,winners:type==='ZERO'?[]:seats.slice(0,solo(type)?1:2),points:type==='ZERO'?0:7,bock:type!=='ZERO'&&bock};
   validate(g,r,result);g.rounds[r]=result;
   assert.equal(g.names.reduce((total,_,s)=>total+delta(g,r,s),0),0);checks++;
   if(solo(type)){assert.equal(delta(g,r,seats[0]),21*(bock?2:1));checks++;}
  }
 }
 turns.forEach(c=>assert.equal(c,4));assert.equal(dealer(g,n),first);
}
const g={names:['A','B','C','D','E','F'],firstDealer:0,partnerOffset:3,rounds:[{type:'NORMAL',winners:[1,2],points:3,bock:false},{type:'SOLO',winners:[3],points:2,bock:true}]};
assert.deepEqual(scores(g),[-4,3,-1,12,-3,-7]);g.rounds[0]={type:'NORMAL',winners:[1,4],points:4,bock:false};assert.deepEqual(scores(g),[-4,4,-8,12,4,-8]);assert.equal(sum(g),8);
assert.throws(()=>validate(g,0,{type:'NORMAL',winners:[0,1],points:3,bock:false}));
console.log(`Passed ${checks} scoring and rotation checks, including solo, Bock, bench and edit cases.`);

assert.deepEqual(ranking(g),[3,1,4,0,2,5]);
assert.equal(dealer(g,g.rounds.length),2);
