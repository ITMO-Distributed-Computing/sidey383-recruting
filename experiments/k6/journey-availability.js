import { Counter } from 'k6/metrics';
import { fixture, jsonRequest } from './fixture.js';

const attempted = new Counter('probe_attempted');
const successful = new Counter('probe_successful');
const deadlineMs = 2000;

export const options = {
  scenarios: {
    probe: {
      executor: 'constant-arrival-rate',
      rate: 2,
      timeUnit: '1s',
      duration: __ENV.DURATION || '38s',
      preAllocatedVUs: 10,
      maxVUs: 30,
      gracefulStop: '8s'
    }
  },
  insecureSkipTLSVerify: __ENV.INSECURE_TLS === 'true'
};

export const setup = fixture;

function submitApplication(data) {
  const profile = jsonRequest('GET', `/job-seekers/${data.seekerId}`, null, data.seeker, 'probe-profile');
  if (profile?.id !== data.seekerId) return false;

  const vacancy = jsonRequest('POST', '/vacancies', { title: 'Availability probe' }, data.employer, 'probe-vacancy', 201);
  if (!vacancy?.id) return false;

  const application = jsonRequest('POST', '/applications',
    { vacancyId: vacancy.id, resumeId: data.resumeId }, data.seeker, 'probe-apply', 201);
  return Boolean(application?.id) && application.vacancyId === vacancy.id && application.resumeId === data.resumeId;
}

export default function (data) {
  attempted.add(1);
  const started = Date.now();
  const submitted = submitApplication(data);
  successful.add(submitted && Date.now() - started <= deadlineMs ? 1 : 0);
}

export function handleSummary(data) {
  const attemptedCount = data.metrics.probe_attempted?.values.count || 0;
  const good = data.metrics.probe_successful?.values.count || 0;
  const dropped = data.metrics.dropped_iterations?.values.count || 0;
  const total = attemptedCount + dropped;
  const result = {
    successful: good,
    attempted: attemptedCount,
    dropped,
    sampledAvailability: total ? good / total : null,
    metrics: data
  };
  return { [__ENV.SUMMARY_FILE || 'experiments/results/journey-availability.json']: JSON.stringify(result, null, 2) };
}
