import {provideHttpClient} from '@angular/common/http';
import {HttpTestingController, provideHttpClientTesting} from '@angular/common/http/testing';
import {TestBed} from '@angular/core/testing';
import {provideRouter} from '@angular/router';
import {RouterTestingHarness} from '@angular/router/testing';
import {routes} from './app.routes';

it('links courses to their own roster and handles an empty roster', async () => {
  TestBed.configureTestingModule({
    providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()],
  });
  const http = TestBed.inject(HttpTestingController);
  const base = 'http://localhost:8082/api/courses';
  const harness = await RouterTestingHarness.create('/courses');
  http.expectOne(base).flush([{id: 7, name: 'Programozás'}]);
  harness.detectChanges();
  const link = harness.routeNativeElement!.querySelector('a')!;
  expect(link.pathname).toBe('/courses/7/students');
  await harness.navigateByUrl(link.pathname);
  http.expectOne(base + '/7/students').flush([{id: 1, name: 'Anna', email: 'a@example.com'}]);
  harness.detectChanges();
  expect(harness.routeNativeElement!.textContent).toContain('Anna');
  expect(harness.routeNativeElement!.textContent).toContain('a@example.com');

  await harness.navigateByUrl('/courses/8/students');
  http.expectOne(base + '/8/students').flush([]);
  harness.detectChanges();
  expect(harness.routeNativeElement!.querySelector('table')).toBeNull();
  expect(harness.routeNativeElement!.textContent).toContain('senki');
  http.verify();
});
