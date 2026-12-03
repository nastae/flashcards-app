import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class SoundEffectService {
  private readonly successAudio = new Audio('assets/sounds/success.mp3');

  playSuccess(): void {
    this.successAudio.currentTime = 0;
    void this.successAudio.play().catch(() => {});
  }
}
