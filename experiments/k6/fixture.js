import http from 'k6/http';
import { check, fail } from 'k6';
export const BASE = (__ENV.BASE_URL || 'https://localhost').replace(/\/$/, '');
export const TIMEOUT = __ENV.REQUEST_TIMEOUT || '5s';
export function params(token, operation) {
  return {headers: {'Authorization': `Bearer ${token}`, 'Content-Type': 'application/json'},
    timeout: TIMEOUT, tags: {operation, name: operation}};
}
export function jsonRequest(method, path, body, token, operation, expected=200) {
  const response = http.request(method, BASE + path, body === null ? null : JSON.stringify(body), params(token, operation));
  const ok = check(response, {[`${operation}: expected status`]: r => r.status === expected});
  if (!ok) return null;
  try { return response.json(); } catch (_) { return null; }
}
export function fixture() {
  const run = __ENV.RUN_ID || `${Date.now()}-${Math.floor(Math.random()*1000000)}`;
  const password = 'Experiment-password-2026';
  const employerEmail = `employer-${run}@load.invalid`;
  const seekerEmail = `seeker-${run}@load.invalid`;
  const employer = jsonRequest('POST', '/employers', {email: employerEmail, password, companyName: 'Load Test'}, '', 'seed-employer', 201);
  const seeker = jsonRequest('POST', '/job-seekers', {email: seekerEmail, password, firstName: 'Load', lastName: 'Test'}, '', 'seed-seeker', 201);
  if (!employer || !seeker) fail('Fixture registration failed');
  const et = jsonRequest('POST', '/auth/login', {email: employerEmail, password}, '', 'seed-login');
  const st = jsonRequest('POST', '/auth/login', {email: seekerEmail, password}, '', 'seed-login');
  if (!et || !st) fail('Fixture login failed');
  const vacancy = jsonRequest('POST', '/vacancies', {title: 'Fixture vacancy'}, et.token, 'seed-vacancy', 201);
  const upload = http.post(BASE+'/resumes', {file: http.file('x'.repeat(1024), 'fixture.txt', 'text/plain')},
    {headers: {Authorization: `Bearer ${st.token}`}, timeout: TIMEOUT, tags: {operation: 'seed-resume'}});
  if (!vacancy || upload.status !== 201) fail('Fixture creation failed');
  return {employer: et.token, seeker: st.token, vacancyId: vacancy.id, resumeId: upload.json().id, seekerId: seeker.id};
}
