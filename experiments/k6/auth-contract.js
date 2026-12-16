import http from 'k6/http';
import { check } from 'k6';
import { BASE, fixture, params } from './fixture.js';
export const options={vus:1,iterations:1,insecureSkipTLSVerify:__ENV.INSECURE_TLS==='true',thresholds:{checks:['rate==1']}};
export const setup=fixture;
export default function(data) {
  let response=http.get(BASE+'/vacancies');
  check(response,{'missing token rejected':r=>r.status===401});
  response=http.get(BASE+'/vacancies',{headers:{Authorization:'Bearer invalid'}});
  check(response,{'invalid token rejected':r=>r.status===401});
  const p=params(data.seeker,'identity-spoof');
  p.headers['X-User-Id']='999999'; p.headers['X-User-Role']='EMPLOYER';
  response=http.post(BASE+'/vacancies',JSON.stringify({title:'Must not be created',employerId:999999}),p);
  check(response,{'spoofed role cannot create vacancy':r=>r.status===403});
  response=http.get(BASE+'/internal/vacancies/1',params(data.employer,'private-endpoint'));
  check(response,{'internal API not exposed':r=>r.status===404});
}
