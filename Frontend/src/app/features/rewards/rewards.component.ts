<<<<<<< HEAD
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RewardCatalogItem, RewardProfile, RewardTransaction } from './models/reward.model';
import { RewardSummaryApiService } from './services/rewards.api.service';
import { LocalUserService } from '../../core/services/local-user.service';

=======
import { Component } from '@angular/core';
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
@Component({
  standalone: true,
  template: `<section class="page-wrap">
    <div class="eyebrow">ECOCOLLECT FEATURE</div>
    <h1 class="page-title">Eco rewards</h1>
    <p class="page-subtitle">Track eco-points, badges, achievements and rankings.</p>
    <article class="panel" style="margin-top:24px">
      <span class="pill">Design-stage feature</span>
      <h2>Rewards & Eco-Points Service</h2>
      <p>This area is reserved for the Rewards & Eco-Points Service. Its data will be loaded from the backend through the API Gateway.</p>
      <p><b>API Gateway:</b> <code>http://localhost:8080/api</code></p>
      <p class="muted">Replace this placeholder with API-backed lists, forms and detail views after the team finalizes the REST contracts.</p>
    </article>
  </section>`,
  styles: [`.panel h2{font:700 19px Manrope,sans-serif;margin:18px 0 10px}.panel p{font-size:13px;color:var(--muted);line-height:1.7}.panel code{font-size:11px}`]
})
<<<<<<< HEAD
export class RewardsComponent implements OnInit {
  private api = inject(RewardSummaryApiService);
  private localUser = inject(LocalUserService);

  leaderboard = signal<RewardProfile[]>([]);
  catalog = signal<RewardCatalogItem[]>([]);
  transactions = signal<RewardTransaction[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getLeaderboard().subscribe({
      next: d => this.leaderboard.set(d),
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.message || err.message}`)
    });
    this.api.getCatalog().subscribe({ next: d => this.catalog.set(d), error: () => {} });
    this.api.getTransactions().subscribe({ next: d => this.transactions.set(d), error: () => {} });
  }

  redeem(itemId: number): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    const uid = this.localUser.userId;
    this.api.redeem(uid, itemId).subscribe({
      next: p => { this.infoMsg.set(`Redeemed! Remaining points: ${p.totalPoints}`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.detail || err.message}`)
    });
  }
}
=======
export class RewardsComponent {}
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
