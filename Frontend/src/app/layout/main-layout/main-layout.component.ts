import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
<<<<<<< HEAD
import { LocalUserService } from '../../core/services/local-user.service';
import { NotificationItem, NotificationsApiService } from '../../core/services/notifications.api.service';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="shell">
      <aside class="sidebar">
        <a class="brand" routerLink="/dashboard"><b>E</b><span>EcoCollect<small>SMART WASTE PLATFORM</small></span></a>
        <label>WORKSPACE</label>
        <nav>
          <a routerLink="/dashboard" routerLinkActive="active">▦ &nbsp; Overview</a>
          <a routerLink="/reports" routerLinkActive="active">⌖ &nbsp; Reports</a>
          <a routerLink="/collections" routerLinkActive="active">♧ &nbsp; Collections</a>
          <a routerLink="/recycling-centers" routerLinkActive="active">♻ &nbsp; Recycling centers</a>
          <a routerLink="/campaigns" routerLinkActive="active">◎ &nbsp; Campaigns</a>
          <a routerLink="/rewards" routerLinkActive="active">✧ &nbsp; Eco rewards</a>
          <a routerLink="/impact" routerLinkActive="active">↗ &nbsp; Environmental impact</a>
            <a routerLink="/admin" routerLinkActive="active">⚙ &nbsp; Admin</a>

        </nav>
      </aside>
      <main>
        <header>
          <span>EcoCollect / API Gateway (<code>:8030</code>)</span>
          <div class="header-right">
            <button class="notif-btn" (click)="toggleNotifs()">
              🔔 Notifications ({{ unreadCount() }})
            </button>
            <b>Local user: {{ localUser.userId }}</b>
          </div>
        </header>
        @if (showNotifs()) {
          <div class="notif-drawer">
            <div class="notif-head">
              <strong>Notifications</strong>
              <button (click)="loadNotifs()">Refresh</button>
            </div>
            @if (notifications().length === 0) {
              <p class="muted">No notifications yet.</p>
            } @else {
              @for (n of notifications(); track n.id) {
                <div class="notif-item" [class.unread]="n.status === 'UNREAD'">
                  <div>
                    <b>{{ n.title }}</b> <small>({{ n.sourceService }})</small>
                    <p>{{ n.message }}</p>
                  </div>
                  @if (n.status === 'UNREAD') {
                    <button (click)="markRead(n.id)">Mark read</button>
                  }
                </div>
              }
            }
          </div>
        }
        <router-outlet />
      </main>
    </div>
  `,
  styles: [`
    .shell{min-height:100vh;display:grid;grid-template-columns:245px 1fr}
    .sidebar{background:#123f32;color:#eaf4ee;padding:24px 17px;display:flex;flex-direction:column}
    .brand{display:flex;gap:10px;align-items:center;font:800 18px Manrope,sans-serif;margin:4px 5px 35px}
    .brand b{background:#a8d7b8;color:#123f32;border-radius:10px;padding:8px 12px}
    .brand small{display:block;font:600 8px 'DM Sans';letter-spacing:.1em;color:#9fbaad}
    .sidebar label{font-size:10px;color:#9fbaad;margin:0 10px 12px}
    nav{display:grid;gap:5px}
    nav a{padding:12px;border-radius:8px;color:#c5d9ce;font-size:13px}
    nav a.active,nav a:hover{background:#245c48;color:white}
    .sidebar button{margin-top:auto;border:0;border-radius:9px;padding:11px;background:#d6eddd;color:#174b39;font-weight:700;cursor:pointer}
    main{min-width:0;position:relative}
    header{height:65px;background:white;border-bottom:1px solid var(--line);display:flex;align-items:center;justify-content:space-between;padding:0 30px;font-size:12px}
    .header-right{display:flex;align-items:center;gap:10px}
    .role-badge{background:var(--green-100);color:var(--green-700);padding:3px 8px;border-radius:99px;font-size:10px;font-weight:700}
    .notif-btn{background:#f2f7f3;border:1px solid var(--line);border-radius:8px;padding:6px 10px;cursor:pointer;font-size:12px;font-weight:600}
    .notif-drawer{position:absolute;right:24px;top:72px;width:360px;max-height:420px;overflow:auto;background:white;border:1px solid var(--line);border-radius:14px;padding:16px;box-shadow:0 16px 36px rgba(0,0,0,.12);z-index:20}
    .notif-head{display:flex;justify-content:space-between;align-items:center;margin-bottom:10px}
    .notif-item{border-top:1px solid var(--line);padding:10px 0;display:flex;justify-content:space-between;gap:8px;font-size:12px}
    .notif-item.unread{background:#f7fbf8;padding:10px;border-radius:8px}
    .notif-item p{margin:4px 0 0;color:var(--muted)}
    .muted{color:var(--muted);font-size:12px}
    @media(max-width:750px){.shell{grid-template-columns:1fr}.sidebar{padding:15px}.brand{margin:0 0 15px}nav{grid-template-columns:repeat(2,1fr)}.sidebar button{margin-top:15px}header{padding:0 16px}}
  `]
})
export class MainLayoutComponent implements OnInit {
  localUser = inject(LocalUserService);
  private notifApi = inject(NotificationsApiService);

  showNotifs = signal(false);
  notifications = signal<NotificationItem[]>([]);

  ngOnInit(): void {
    this.loadNotifs();
  }


  unreadCount(): number {
    return this.notifications().filter(n => n.status === 'UNREAD').length;
  }

  toggleNotifs(): void {
    this.showNotifs.update(v => !v);
    if (this.showNotifs()) {
      this.loadNotifs();
    }
  }

  loadNotifs(): void {
    const uid = this.localUser.userId;
    this.notifApi.getForUser(uid).subscribe({
      next: items => this.notifications.set(items),
      error: () => {}
    });
  }

  markRead(id: number): void {
    this.notifApi.markRead(id).subscribe({
      next: () => this.loadNotifs()
    });
  }

}
=======
import { AuthService } from '../../core/auth/auth.service';
@Component({
 selector:'app-main-layout',standalone:true,imports:[RouterOutlet,RouterLink,RouterLinkActive],
 template:`<div class="shell"><aside class="sidebar">
 <a class="brand" routerLink="/dashboard"><b>E</b><span>EcoCollect<small>SMART WASTE PLATFORM</small></span></a>
 <label>WORKSPACE</label><nav>
 <a routerLink="/dashboard" routerLinkActive="active">▦ &nbsp; Overview</a>
 <a routerLink="/reports" routerLinkActive="active">⌖ &nbsp; Reports</a>
 <a routerLink="/collections" routerLinkActive="active">♧ &nbsp; Collections</a>
 <a routerLink="/recycling-centers" routerLinkActive="active">♻ &nbsp; Recycling centers</a>
 <a routerLink="/campaigns" routerLinkActive="active">◎ &nbsp; Campaigns</a>
 <a routerLink="/rewards" routerLinkActive="active">✧ &nbsp; Eco rewards</a>
 <a routerLink="/impact" routerLinkActive="active">↗ &nbsp; Environmental impact</a></nav>
 <button (click)="login()">Sign in with Keycloak</button></aside>
 <main><header><span>EcoCollect / Community workspace</span><b>{{auth.username}}</b></header><router-outlet /></main></div>`,
 styles:[`.shell{min-height:100vh;display:grid;grid-template-columns:245px 1fr}.sidebar{background:#123f32;color:#eaf4ee;padding:24px 17px;display:flex;flex-direction:column}.brand{display:flex;gap:10px;align-items:center;font:800 18px Manrope,sans-serif;margin:4px 5px 45px}.brand b{background:#a8d7b8;color:#123f32;border-radius:10px;padding:8px 12px}.brand small{display:block;font:600 8px 'DM Sans';letter-spacing:.1em;color:#9fbaad}.sidebar label{font-size:10px;color:#9fbaad;margin:0 10px 12px}nav{display:grid;gap:5px}nav a{padding:12px;border-radius:8px;color:#c5d9ce;font-size:13px}nav a.active,nav a:hover{background:#245c48;color:white}.sidebar button{margin-top:auto;border:0;border-radius:9px;padding:11px;background:#d6eddd;color:#174b39;font-weight:700;cursor:pointer}main{min-width:0}header{height:65px;background:white;border-bottom:1px solid var(--line);display:flex;align-items:center;justify-content:space-between;padding:0 30px;font-size:12px}@media(max-width:750px){.shell{grid-template-columns:1fr}.sidebar{padding:15px}.brand{margin:0 0 15px}nav{grid-template-columns:repeat(2,1fr)}.sidebar button{margin-top:15px}header{padding:0 16px}}`]
})
export class MainLayoutComponent { auth=inject(AuthService); login():void{void this.auth.login();} }
>>>>>>> parent of a8b15cc (Complete Checkpoint 2 microservices)
