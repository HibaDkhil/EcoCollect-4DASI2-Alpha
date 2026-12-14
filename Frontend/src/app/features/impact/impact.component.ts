import { Component } from '@angular/core';
@Component({
  standalone: true,
  template: `<section class="page-wrap">
    <div class="eyebrow">ECOCOLLECT FEATURE</div>
    <h1 class="page-title">Environmental impact</h1>
    <p class="page-subtitle">Explore waste collected, waste recycled and estimated CO2 savings.</p>
    <article class="panel" style="margin-top:24px">
      <span class="pill">Design-stage feature</span>
      <h2>Impact Analytics Service</h2>
      <p>This area is reserved for the Impact Analytics Service. Its data will be loaded from the backend through the API Gateway.</p>
      <p><b>API Gateway:</b> <code>http://localhost:8080/api</code></p>
      <p class="muted">Replace this placeholder with API-backed lists, forms and detail views after the team finalizes the REST contracts.</p>
    </article>
  </section>`,
  styles: [`.panel h2{font:700 19px Manrope,sans-serif;margin:18px 0 10px}.panel p{font-size:13px;color:var(--muted);line-height:1.7}.panel code{font-size:11px}`]
})
<<<<<<< HEAD
export class ImpactComponent implements OnInit {
  private api = inject(ImpactSummaryApiService);

  events = signal<ImpactEvent[]>([]);
  savings = signal<CarbonSaving[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');
  form = { material: 'PLASTIC', recycledWeight: 10, emissionFactor: 1.8, emissionFactorSource: 'EPA WARM v16' };

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getEvents().subscribe({
      next: p => this.events.set(p.content),
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
    this.api.getCarbonSavings().subscribe({ next: p => this.savings.set(p.content), error: () => {} });
  }

  calculate(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.calculateCarbonSaving(this.form).subscribe({
      next: s => { this.infoMsg.set(`Calculated: ${s.co2Saved} kg CO2 saved.`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires AGENT or ADMIN role.' : err.message}`)
    });
  }
}
=======
export class ImpactComponent {}
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
