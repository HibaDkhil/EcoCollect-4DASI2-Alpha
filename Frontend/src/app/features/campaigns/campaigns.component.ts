import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Campaign } from './models/campaign.model';
import { CampaignApiService } from './services/campaigns.api.service';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">CAMPAIGN SERVICE</div>
      <h1 class="page-title">Environmental Campaigns</h1>
      <p class="page-subtitle">Join community cleanups (awards 30 eco-points via Reward Feign & sends RabbitMQ notification) or create campaigns (Organizer / Admin).</p>

      @if (errorMsg()) { <div class="err">{{ errorMsg() }}</div> }
      @if (infoMsg()) { <div class="ok">{{ infoMsg() }}</div> }

      <article class="panel" style="margin-top:20px">
        <h3>Create Campaign (Organizer / Admin)</h3>
        <form (ngSubmit)="create()" class="grid-form">
          <input [(ngModel)]="form.title" name="title" placeholder="Title" required />
          <input [(ngModel)]="form.location" name="location" placeholder="Location" />
          <input [(ngModel)]="form.startDate" name="startDate" type="date" required />
          <input [(ngModel)]="form.endDate" name="endDate" type="date" required />
          <input [(ngModel)]="form.description" name="description" placeholder="Description" required />
          <button type="submit" class="primary-btn">Create Campaign</button>
        </form>
      </article>

      <article class="panel" style="margin-top:20px">
        <h3>Campaigns ({{ campaigns().length }})</h3>
        <table>
          <thead><tr><th>ID</th><th>Title</th><th>Dates</th><th>Location</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            @for (c of campaigns(); track c.id) {
              <tr>
                <td>#{{ c.id }}</td>
                <td><b>{{ c.title }}</b><br><small>{{ c.description }}</small></td>
                <td>{{ c.startDate }} → {{ c.endDate }}</td>
                <td>{{ c.location || '—' }}</td>
                <td><span class="pill">{{ c.status }}</span></td>
                <td class="actions">
                  <button (click)="join(c.id)" class="primary-btn">Join (+30 pts)</button>
                  <button (click)="remove(c.id)" class="del-btn">Delete (Org/Admin)</button>
                </td>
              </tr>
            }
          </tbody>
        </table>
      </article>
    </section>
  `,
  styles: [`
    .grid-form{display:grid;grid-template-columns:repeat(3,1fr);gap:10px;margin-top:12px}
    input{padding:10px;border:1px solid var(--line);border-radius:8px;font:inherit}
    table{width:100%;border-collapse:collapse;font-size:13px;margin-top:12px}
    th,td{text-align:left;padding:10px;border-bottom:1px solid var(--line)}
    .actions{display:flex;gap:6px;flex-wrap:wrap}
    .del-btn{background:#fdeaea;color:#9b1c1c;border:1px solid #f5c2c2;border-radius:8px;padding:8px 12px;cursor:pointer;font-size:12px}
    .err{margin-top:14px;padding:12px;border-radius:10px;background:#fdeaea;color:#9b1c1c;font-size:13px}
    .ok{margin-top:14px;padding:12px;border-radius:10px;background:var(--green-100);color:var(--green-900);font-size:13px}
  `]
})
export class CampaignsComponent implements OnInit {
  private api = inject(CampaignApiService);
  private auth = inject(AuthService);

  campaigns = signal<Campaign[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');
  form = { title: '', description: '', location: '', startDate: '2026-12-20', endDate: '2026-12-21' };

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getAll().subscribe({
      next: data => this.campaigns.set(data),
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 401 ? 'Unauthorized — sign in with Keycloak.' : err.message}`)
    });
  }

  create(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.create({ ...this.form, organizerId: this.auth.username }).subscribe({
      next: c => { this.infoMsg.set(`Campaign #${c.id} created.`); this.form.title = ''; this.form.description = ''; this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires ORGANIZER or ADMIN role.' : (err.error?.message || err.message)}`)
    });
  }

  join(id: number): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    const uid = this.auth.isAuthenticated ? this.auth.username : 'citizen';
    this.api.participate(id, uid).subscribe({
      next: res => this.infoMsg.set(`Joined '${res.campaignTitle}'! Points awarded: ${res.pointsAwarded}${res.rewardServiceFallback ? ' (Reward service fallback)' : ''}.`),
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
  }

  remove(id: number): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.delete(id).subscribe({
      next: () => { this.infoMsg.set(`Campaign #${id} deleted.`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires ORGANIZER or ADMIN role.' : err.message}`)
    });
  }
}
