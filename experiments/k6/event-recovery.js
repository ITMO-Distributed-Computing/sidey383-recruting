import http from 'k6/http';
import { sleep, fail } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { BASE, fixture, jsonRequest, params } from './fixture.js';
const delay=new Trend('event_propagation_ms',true);
const success=new Rate('event_recovered');
export const options={vus:1,iterations:1,insecureSkipTLSVerify:__ENV.INSECURE_TLS==='true',thresholds:{event_recovered:['rate==1']}};
export const setup=fixture;
export default function(data){
  const app=jsonRequest('POST','/applications',{vacancyId:data.vacancyId,resumeId:data.resumeId},data.seeker,'apply',201);
  if(!app)fail('Could not create application before closure');
  const start=Date.now();
  const closed=jsonRequest('PATCH',`/vacancies/${data.vacancyId}`,{status:'CLOSED'},data.employer,'close');
  if(!closed)fail('Closure failed');
  const deadline=start+Number(__ENV.EVENT_DEADLINE_MS||180000);
  while(Date.now()<deadline){
    const response=http.get(`${BASE}/applications/${app.id}`,params(data.seeker,'poll-application'));
    let status;try{status=response.json().status;}catch(_){status=null;}
    if(response.status===200&&status==='CANCELLED'){delay.add(Date.now()-start);success.add(true);return;}
    sleep(1);
  }
  success.add(false);fail('Event was not applied before deadline');
}
