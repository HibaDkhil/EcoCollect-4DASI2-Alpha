import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class LocalUserService {
  // Business records still require a user identifier, even without authentication.
  readonly userId = 'citizen';
}
