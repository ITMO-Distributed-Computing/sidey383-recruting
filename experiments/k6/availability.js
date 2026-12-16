import http from 'k6/http';
import { Counter } from 'k6/metrics';
import { BASE, fixture } from './fixture.js';
const attempted = new Counter('probe_attempted');
const successful = new Counter('probe_successful');
export const options = {
  scenarios: {probe:{executor:'constant-arrival-rate',rate:Number(__ENV.PROBE_RATE||2),timeUnit:'1s',
    duration:__ENV.DURATION||'30m',preAllocatedVUs:10,maxVUs:30,gracefulStop:'5s'}},
  insecureSkipTLSVerify: __ENV.INSECURE_TLS === 'true'
};
export const setup = fixture;
export default function(data) {
  attempted.add(1);
  const response=http.get(`${BASE}/vacancies/${data.vacancyId}`,{
    headers:{Authorization:`Bearer ${data.seeker}`},timeout:'2s',tags:{name:'availability-probe'}});
  let id;
  try { id=response.json().id; } catch (_) { id=null; }
  successful.add(response.status===200 && id===data.vacancyId && response.timings.duration<=1000 ? 1 : 0);
}
export function handleSummary(data) {
  const attemptedCount=data.metrics.probe_attempted?.values.count||0;
  const good=data.metrics.probe_successful?.values.count||0;
  const dropped=data.metrics.dropped_iterations?.values.count||0;
  const result={successful:good,attempted:attemptedCount,dropped,
    sampledAvailability:attemptedCount+dropped ? good/(attemptedCount+dropped) : null,metrics:data};
  return {[__ENV.SUMMARY_FILE||'experiments/results/availability-summary.json']:JSON.stringify(result,null,2)};
}
