import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CarbonSaving, ImpactEvent } from './models/impact.model';
import { ImpactSummaryApiService } from './services/impact.api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">IMPACT ANALYTICS SERVICE (MongoDB)</div>
      <h1 class="page-title">Environmental Impact & CO2 Savings</h1>
      <p class="page-subtitle">Monitor ingested impact events and calculate documented CO2 savings.</p>

      @if (errorMsg()) { <div class="err">{{ errorMsg() }}</div> }
      @if (infoMsg()) { <div class="ok">{{ infoMsg() }}</div> }

      <article class="panel" style="margin-top:20px">
        <h3>Calculate CO2 Saving (Agent / Admin)</h3>
        <form (ngSubmit)="calculate()" class="grid-form">
          <input [(ngModel)]="form.material" name="material" placeholder="Material (e.g. PLASTIC)" required />
          <input [(ngModel)]="form.recycledWeight" name="recycledWeight" type="number" step="0.5" min="0.1" placeholder="Weight (kg)" required />
          <input [(ngModel)]="form.emissionFactor" name="emissionFactor" type="number" step="0.1" min="0.1" placeholder="Factor (e.g. 1.8)" required />
          <input [(ngModel)]="form.emissionFactorSource" name="emissionFactorSource" placeholder="Source citation" required />
          <button type="submit" class="primary-btn">Calculate</button>
        </form>
      </article>

      <div class="grid2">
        <article class="panel">
          <h3>Impact Events ({{ events().length }})</h3>
          <table>
            <thead><tr><th>Type</th><th>Source</th><th>Processed</th></tr></thead>
            <tbody>
              @for (e of events(); track e.id) {
                <tr><td><b>{{ e.eventType }}</b></td><td>{{ e.sourceService }}</td><td><span class="pill">{{ e.processed ? 'YES' : 'NO' }}</span></td></tr>
              }
            </tbody>
          </table>
        </article>

        <article class="panel">
          <h3>CO2 Savings ({{ savings().length }})</h3>
          <table>
            <thead><tr><th>Material</th><th>Weight</th><th>CO2 Saved</th></tr></thead>
            <tbody>
              @for (s of savings(); track s.id) {
                <tr><td>{{ s.material }}</td><td>{{ s.recycledWeight }} kg</td><td><b>{{ s.co2Saved }} kg</b></td></tr>
              }
            </tbody>
          </table>
        </article>
      </div>
    </section>
  `,
  styles: [`
    .grid-form{display:grid;grid-template-columns:repeat(5,1fr);gap:10px;margin-top:12px}
    .grid2{display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-top:20px}
    input{padding:10px;border:1px solid var(--line);border-radius:8px;font:inherit}
    table{width:100%;border-collapse:collapse;font-size:13px;margin-top:10px}
    th,td{text-align:left;padding:10px;border-bottom:1px solid var(--line)}
    .err{margin-top:14px;padding:12px;border-radius:10px;background:#fdeaea;color:#9b1c1c;font-size:13px}
    .ok{margin-top:14px;padding:12px;border-radius:10px;background:var(--green-100);color:var(--green-900);font-size:13px}
    @media(max-width:900px){.grid-form,.grid2{grid-template-columns:1fr}}
  `]
})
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
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 401 ? 'Unauthorized — sign in with Keycloak.' : err.message}`)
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
