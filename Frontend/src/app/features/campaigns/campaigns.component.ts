<<<<<<< HEAD
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Campaign } from './models/campaign.model';
import { CampaignApiService } from './services/campaigns.api.service';
import { LocalUserService } from '../../core/services/local-user.service';

=======
import { Component } from '@angular/core';
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
@Component({
  standalone: true,
  template: `<section class="page-wrap">
    <div class="eyebrow">ECOCOLLECT FEATURE</div>
    <h1 class="page-title">Campaigns</h1>
    <p class="page-subtitle">Discover campaigns, join initiatives and follow participation.</p>
    <article class="panel" style="margin-top:24px">
      <span class="pill">Design-stage feature</span>
      <h2>Environmental Campaign Service</h2>
      <p>This area is reserved for the Environmental Campaign Service. Its data will be loaded from the backend through the API Gateway.</p>
      <p><b>API Gateway:</b> <code>http://localhost:8080/api</code></p>
      <p class="muted">Replace this placeholder with API-backed lists, forms and detail views after the team finalizes the REST contracts.</p>
    </article>
  </section>`,
  styles: [`.panel h2{font:700 19px Manrope,sans-serif;margin:18px 0 10px}.panel p{font-size:13px;color:var(--muted);line-height:1.7}.panel code{font-size:11px}`]
})
<<<<<<< HEAD
export class CampaignsComponent implements OnInit {
  private api = inject(CampaignApiService);
  private localUser = inject(LocalUserService);

  campaigns = signal<Campaign[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');
  form = { title: '', description: '', location: '', startDate: '2026-12-20', endDate: '2026-12-21' };

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getAll().subscribe({
      next: data => this.campaigns.set(data),
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
  }

  create(): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    this.api.create({ ...this.form, organizerId: this.localUser.userId }).subscribe({
      next: c => { this.infoMsg.set(`Campaign #${c.id} created.`); this.form.title = ''; this.form.description = ''; this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 403 ? 'Forbidden — requires ORGANIZER or ADMIN role.' : (err.error?.message || err.message)}`)
    });
  }

  join(id: number): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    const uid = this.localUser.userId;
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
=======
export class CampaignsComponent {}
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
