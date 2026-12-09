import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ReportApiService } from '../reports/services/reports.api.service';
import { CollectionApiService } from '../collections/services/collections.api.service';
import { RecyclingCenterApiService } from '../recycling/services/recycling.api.service';
import { CampaignApiService } from '../campaigns/services/campaigns.api.service';
import { ImpactSummaryApiService } from '../impact/services/impact.api.service';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <section class="page-wrap">
      <div class="eyebrow">COMMUNITY OVERVIEW</div>
      <h1 class="page-title">A cleaner city starts here.</h1>
      <p class="page-subtitle">Live indicators loaded through the Spring Cloud API Gateway with Keycloak JWT authentication.</p>

      @if (!auth.isAuthenticated) {
        <div class="alert">
          You are browsing as guest. <button class="primary-btn" (click)="auth.login()">Sign in with Keycloak</button> to load protected API data.
        </div>
      }

      <div class="stats">
        <article class="panel"><small>Environmental reports</small><strong>{{ reportCount() }}</strong><em>Report Service (:8081)</em></article>
        <article class="panel"><small>Collection requests</small><strong>{{ collectionCount() }}</strong><em>Collection Service (:8082)</em></article>
        <article class="panel"><small>Recycling centers</small><strong>{{ centerCount() }}</strong><em>Recycling Service (:8083)</em></article>
        <article class="panel"><small>Active campaigns</small><strong>{{ campaignCount() }}</strong><em>Campaign Service (:8084)</em></article>
        <article class="panel"><small>Impact events</small><strong>{{ impactCount() }}</strong><em>Impact Analytics (:8086)</em></article>
      </div>

      <article class="panel">
        <h2>Explore EcoCollect</h2>
        <div class="links">
          <a routerLink="/reports"><b>Report an issue</b><span>Illegal dumping, overflowing bins and pollution.</span></a>
          <a routerLink="/collections"><b>Waste collections</b><span>Pickup requests, nearby recycling centers, and tasks.</span></a>
          <a routerLink="/recycling-centers"><b>Recycling centers</b><span>Browse centers, accepted materials, and log drop-offs.</span></a>
          <a routerLink="/campaigns"><b>Environmental campaigns</b><span>Join local initiatives and earn eco-points.</span></a>
          <a routerLink="/rewards"><b>Eco rewards</b><span>Track points, badges, leaderboard, and redeem items.</span></a>
          <a routerLink="/impact"><b>Environmental impact</b><span>Explore impact events and CO2 savings.</span></a>
        </div>
      </article>
    </section>
  `,
  styles: [`
    .alert{margin:16px 0;padding:14px 18px;background:#fff8e6;border:1px solid #f0d78a;border-radius:12px;display:flex;align-items:center;justify-content:space-between;gap:12px;font-size:13px}
    .stats{display:grid;grid-template-columns:repeat(5,1fr);gap:13px;margin:25px 0}
    .stats small{display:block;color:var(--muted);font-size:12px}
    .stats strong{display:block;font:800 28px Manrope;margin:10px 0}
    .stats em{font-style:normal;font-size:10px;color:#87958d}
    .panel h2{font:700 18px Manrope;margin:0 0 18px}
    .links{display:grid;grid-template-columns:repeat(2,1fr);gap:10px}
    .links a{border:1px solid var(--line);border-radius:10px;padding:14px;display:grid;gap:6px}
    .links a b{font-size:12px;color:var(--green-900)}
    .links a span{font-size:11px;color:var(--muted);line-height:1.6}
    @media(max-width:950px){.stats{grid-template-columns:repeat(2,1fr)}}
    @media(max-width:550px){.links{grid-template-columns:1fr}}
  `]
})
export class DashboardComponent implements OnInit {
  auth = inject(AuthService);
  private reportsApi = inject(ReportApiService);
  private collectionsApi = inject(CollectionApiService);
  private recyclingApi = inject(RecyclingCenterApiService);
  private campaignsApi = inject(CampaignApiService);
  private impactApi = inject(ImpactSummaryApiService);

  reportCount = signal<string>('—');
  collectionCount = signal<string>('—');
  centerCount = signal<string>('—');
  campaignCount = signal<string>('—');
  impactCount = signal<string>('—');

  ngOnInit(): void {
    this.reportsApi.getAll().subscribe({ next: d => this.reportCount.set(String(d.length)), error: () => this.reportCount.set('N/A') });
    this.collectionsApi.getRequests().subscribe({ next: d => this.collectionCount.set(String(d.length)), error: () => this.collectionCount.set('N/A') });
    this.recyclingApi.getCenters().subscribe({ next: d => this.centerCount.set(String(d.length)), error: () => this.centerCount.set('N/A') });
    this.campaignsApi.getAll().subscribe({ next: d => this.campaignCount.set(String(d.length)), error: () => this.campaignCount.set('N/A') });
    this.impactApi.getEvents().subscribe({ next: d => this.impactCount.set(String(d.totalElements)), error: () => this.impactCount.set('N/A') });
  }
}
