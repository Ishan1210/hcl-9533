export const base='/v1/user/api', pay='/api/payroll';
export const query=d=>new URLSearchParams(d).toString();
export const nums=(d,keys)=>({...d,...Object.fromEntries(keys.map(k=>[k,Number(d[k])]))});
export async function api(path,method='GET',body){
 const r=await fetch(path,{method,headers:body?{'Content-Type':'application/json'}:{},body:body?JSON.stringify(body):undefined});
 const raw=await r.text();let data;try{data=JSON.parse(raw)}catch{data=raw}
 if(!r.ok)throw new Error(data?.message||`Request failed (HTTP ${r.status})`);return data;
}
