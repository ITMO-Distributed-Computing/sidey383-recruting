import http from 'k6/http';
import exec from 'k6/execution';
import { check } from 'k6';
import { Rate } from 'k6/metrics';
import { BASE, TIMEOUT, fixture, jsonRequest, params } from './fixture.js';
const completed = new Rate('business_success');
const rate = Number(__ENV.RATE || 10);
if (!Number.isInteger(rate) || rate <= 0) throw new Error('RATE must be a positive integer');
export const options = {
  scenarios: {mixed: {executor: 'constant-arrival-rate', rate, timeUnit: '1s',
    duration: __ENV.DURATION || '5m', preAllocatedVUs: Number(__ENV.VUS || 50),
    maxVUs: Number(__ENV.MAX_VUS || 300), gracefulStop: '20s'}},
  thresholds: {
    'http_req_duration{scenario:mixed}': ['p(95)<1000', 'p(99)<2000'],
    'http_req_failed{scenario:mixed}': ['rate<0.01'],
    business_success: ['rate>0.99'], dropped_iterations: ['count==0']
  },
  insecureSkipTLSVerify: __ENV.INSECURE_TLS === 'true',
  summaryTrendStats: ['avg','med','p(90)','p(95)','p(99)','max']
};
export const setup = fixture;
export default function(data) {
  // Deterministic mix per 100 scheduled operations; independent of VU scheduling.
  const slot = exec.scenario.iterationInTest % 100;
  let result;
  if (slot < 60) {
    result = jsonRequest('GET', '/vacancies?page=0&size=50', null, data.seeker, 'list-vacancies');
  } else if (slot < 80) {
    result = jsonRequest('GET', `/vacancies/${data.vacancyId}`, null, data.seeker, 'get-vacancy');
  } else if (slot < 90) {
    result = jsonRequest('POST', '/vacancies', {title: `Vacancy ${exec.scenario.iterationInTest}`}, data.employer, 'create-vacancy', 201);
  } else if (slot < 95) {
    const response = http.post(BASE+'/resumes', {file: http.file('x'.repeat(1024), 'cv.txt', 'text/plain')},
      {headers: {Authorization: `Bearer ${data.seeker}`}, timeout: TIMEOUT, tags: {operation: 'upload-resume', name: 'upload-resume'}});
    result = check(response, {'upload: created': r => r.status === 201});
  } else {
    // Each journey has a fresh vacancy, so duplicate application is never intentional.
    const vacancy = jsonRequest('POST','/vacancies',{title:'Journey vacancy'},data.employer,'journey-vacancy',201);
    if (!vacancy) { completed.add(false); return; }
    const application = jsonRequest('POST','/applications',{vacancyId:vacancy.id,resumeId:data.resumeId},data.seeker,'journey-apply',201);
    if (!application) { completed.add(false); return; }
    const offer = jsonRequest('POST',`/applications/${application.id}/offers`,{type:'INVITE',message:'Invitation'},data.employer,'journey-offer',201);
    if (!offer) { completed.add(false); return; }
    result = jsonRequest('POST',`/offers/${offer.id}/respond`,{type:'ACCEPT',message:'Accepted'},data.seeker,'journey-response',201);
  }
  completed.add(Boolean(result));
}
export function handleSummary(data) {
  return {[__ENV.SUMMARY_FILE || 'experiments/results/load-summary.json']: JSON.stringify(data,null,2)};
}
