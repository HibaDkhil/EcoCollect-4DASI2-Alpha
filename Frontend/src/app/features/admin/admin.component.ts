<<<<<<< HEAD
import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LocalUserService } from '../../core/services/local-user.service';

@Component({
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">ADMINISTRATION</div>
      <h1 class="page-title">Platform Administration</h1>
      <p class="page-subtitle">Local workspace user: <b>{{ localUser.userId }}</b>.</p>
      <div class="grid" style="margin-top:20px">
        <a class="panel link-card" href="http://localhost:8761" target="_blank"><b>Eureka Discovery Dashboard</b><span>http://localhost:8761</span></a>
        <a class="panel link-card" href="http://localhost:8030/swagger-ui.html" target="_blank"><b>API Gateway Swagger UI</b><span>http://localhost:8030/swagger-ui.html</span></a>
        <a class="panel link-card" href="http://localhost:15672" target="_blank"><b>RabbitMQ Management</b><span>http://localhost:15672</span></a>
      </div>
    </section>
  `,
  styles: [`
    .grid{display:grid;grid-template-columns:repeat(2,1fr);gap:14px}
    .link-card{display:grid;gap:6px}
    .link-card span{font-size:12px;color:var(--muted)}
  `]
})
export class AdminComponent {
  localUser = inject(LocalUserService);
}
=======
import { Component } from '@angular/core';
@Component({
  standalone: true,
  template: `<section class="page-wrap">
    <div class="eyebrow">ECOCOLLECT FEATURE</div>
    <h1 class="page-title">Administration</h1>
    <p class="page-subtitle">Administrative screens for authorized EcoCollect administrators.</p>
    <article class="panel" style="margin-top:24px">
      <span class="pill">Design-stage feature</span>
      <h2>Platform administration</h2>
      <p>This area is reserved for the Platform administration. Its data will be loaded from the backend through the API Gateway.</p>
      <p><b>API Gateway:</b> <code>http://localhost:8080/api</code></p>
      <p class="muted">Replace this placeholder with API-backed lists, forms and detail views after the team finalizes the REST contracts.</p>
    </article>
  </section>`,
  styles: [`.panel h2{font:700 19px Manrope,sans-serif;margin:18px 0 10px}.panel p{font-size:13px;color:var(--muted);line-height:1.7}.panel code{font-size:11px}`]
})
export class AdminComponent {}
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
