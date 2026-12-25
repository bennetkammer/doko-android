// Historic types remain readable. New rounds offer Normal, Solo and Nullrunde.
export const types = ['NORMAL','SOLO','ZERO'];
const historicalTypes = [...types,'WEDDING','POVERTY','LONE_WEDDING'];
export const solo = type => type === 'SOLO' || type === 'LONE_WEDDING';
export const dealer = (game,index) => (game.firstDealer+index)%game.names.length;
export const active = (game,index) => game.names.map((_,i)=>i).filter(i=>game.names.length===4 || (i!==dealer(game,index) && (game.names.length!==6 || i!==(dealer(game,index)+game.partnerOffset)%6)));
// A trigger adds a block AFTER its round. Solos in an active phase consume a
// round and add one back. Another trigger queues a block, with no x4 multiplier.
export function bockRemaining(game,index=game.rounds.length) {
 let left=0;
 for(let i=0;i<index;i++) {
  const r=game.rounds[i];
  if(left>0) {if(solo(r.type))left++;left--;}
  if(r.bockStart)left+=game.names.length;
 }
 return left;
}
export const isBock = (game,index) => bockRemaining(game,index)>0 || !!game.rounds[index]?.bock;
// bock is a legacy single-round multiplier. New records use bockStart.
export const value = (round,doubled=!!round.bock) => round.type==='ZERO' ? 0 : round.points*(doubled ? 2 : 1);
export const roundValue = (game,index) => value(game.rounds[index],isBock(game,index));
export function delta(game,index,seat) {
 const r=game.rounds[index];
 if(!active(game,index).includes(seat) || r.type==='ZERO') return 0;
 const won=r.winners.includes(seat);
 return (won ? 1 : -1)*roundValue(game,index)*(solo(r.type) && won===(r.winners.length===1) ? 3 : 1);
}
export const scores = game => game.names.map((_,s)=>game.rounds.reduce((sum,_,r)=>sum+delta(game,r,s),0));
export const sum = game => game.rounds.reduce((total,_,i)=>total+roundValue(game,i),0);
export function validate(game,index,r) {
 if(!historicalTypes.includes(r.type) || index<0 || index>game.rounds.length) throw Error('Invalid round');
 const count=r.winners.length;
 if(new Set(r.winners).size!==count || !r.winners.every(s=>active(game,index).includes(s))) throw Error('Invalid winners');
 if(r.type==='ZERO') {if(count || r.points || r.bock) throw Error('Invalid zero round');}
 else if(!(solo(r.type) ? count===1 || count===3 : count===2) || !Number.isInteger(r.points) || r.points<1 || r.points>999) throw Error('Invalid points or winning side');
}
export function ranking(game) {
 const totals=scores(game);
 return game.names.map((_,seat)=>seat).sort((a,b)=>totals[b]-totals[a] || a-b);
}
