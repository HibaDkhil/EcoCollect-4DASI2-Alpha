import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RewardCatalogItem, RewardProfile, RewardTransaction } from './models/reward.model';
import { RewardSummaryApiService } from './services/rewards.api.service';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">REWARD SERVICE</div>
      <h1 class="page-title">Eco Rewards & Leaderboard</h1>
      <p class="page-subtitle">Earn eco-points from collections, recycling, and campaigns, climb badges, and redeem rewards.</p>

      @if (errorMsg()) { <div class="err">{{ errorMsg() }}</div> }
      @if (infoMsg()) { <div class="ok">{{ infoMsg() }}</div> }

      <div class="grid2">
        <article class="panel">
          <h3>Leaderboard</h3>
          <table>
            <thead><tr><th>User</th><th>Points</th><th>Badge</th></tr></thead>
            <tbody>
              @for (p of leaderboard(); track p.id) {
                <tr><td><b>{{ p.displayName }}</b> ({{ p.userId }})</td><td>{{ p.totalPoints }}</td><td><span class="pill">{{ p.badgeLevel }}</span></td></tr>
              }
            </tbody>
          </table>
        </article>

        <article class="panel">
          <h3>Reward Catalog</h3>
          <table>
            <thead><tr><th>Reward</th><th>Cost</th><th></th></tr></thead>
            <tbody>
              @for (item of catalog(); track item.id) {
                <tr>
                  <td><b>{{ item.title }}</b><br><small>{{ item.description }}</small></td>
                  <td>{{ item.pointsCost }} pts</td>
                  <td><button (click)="redeem(item.id)" class="primary-btn">Redeem</button></td>
                </tr>
              }
            </tbody>
          </table>
        </article>
      </div>

      <article class="panel" style="margin-top:20px">
        <h3>Recent Point Transactions</h3>
        <table>
          <thead><tr><th>User</th><th>Points</th><th>Reason</th><th>Source</th></tr></thead>
          <tbody>
            @for (tx of transactions(); track tx.id) {
              <tr><td>{{ tx.userId }}</td><td>{{ tx.points > 0 ? '+' + tx.points : tx.points }}</td><td>{{ tx.reason }}</td><td><span class="pill">{{ tx.sourceService }}</span></td></tr>
            }
          </tbody>
        </table>
      </article>
    </section>
  `,
  styles: [`
    .grid2{display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-top:20px}
    table{width:100%;border-collapse:collapse;font-size:13px;margin-top:10px}
    th,td{text-align:left;padding:10px;border-bottom:1px solid var(--line)}
    .err{margin-top:14px;padding:12px;border-radius:10px;background:#fdeaea;color:#9b1c1c;font-size:13px}
    .ok{margin-top:14px;padding:12px;border-radius:10px;background:var(--green-100);color:var(--green-900);font-size:13px}
    @media(max-width:850px){.grid2{grid-template-columns:1fr}}
  `]
})
export class RewardsComponent implements OnInit {
  private api = inject(RewardSummaryApiService);
  private auth = inject(AuthService);

  leaderboard = signal<RewardProfile[]>([]);
  catalog = signal<RewardCatalogItem[]>([]);
  transactions = signal<RewardTransaction[]>([]);
  errorMsg = signal('');
  infoMsg = signal('');

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.getLeaderboard().subscribe({
      next: d => this.leaderboard.set(d),
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.status === 401 ? 'Unauthorized — sign in with Keycloak.' : err.message}`)
    });
    this.api.getCatalog().subscribe({ next: d => this.catalog.set(d), error: () => {} });
    this.api.getTransactions().subscribe({ next: d => this.transactions.set(d), error: () => {} });
  }

  redeem(itemId: number): void {
    this.errorMsg.set(''); this.infoMsg.set('');
    const uid = this.auth.isAuthenticated ? this.auth.username : 'citizen';
    this.api.redeem(uid, itemId).subscribe({
      next: p => { this.infoMsg.set(`Redeemed! Remaining points: ${p.totalPoints}`); this.load(); },
      error: err => this.errorMsg.set(`HTTP ${err.status}: ${err.error?.detail || err.message}`)
    });
  }
}
