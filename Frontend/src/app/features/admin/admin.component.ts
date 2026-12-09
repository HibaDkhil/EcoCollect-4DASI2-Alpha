import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">ADMINISTRATION</div>
      <h1 class="page-title">Platform Administration</h1>
      <p class="page-subtitle">Signed in as <b>{{ auth.username }}</b> ({{ auth.roles.join(', ') }}).</p>
      <div class="grid" style="margin-top:20px">
        <a class="panel link-card" href="http://localhost:8761" target="_blank"><b>Eureka Discovery Dashboard</b><span>http://localhost:8761</span></a>
        <a class="panel link-card" href="http://localhost:8080/swagger-ui.html" target="_blank"><b>API Gateway Swagger UI</b><span>http://localhost:8080/swagger-ui.html</span></a>
        <a class="panel link-card" href="http://localhost:8180" target="_blank"><b>Keycloak Admin Console</b><span>http://localhost:8180</span></a>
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
  auth = inject(AuthService);
}
