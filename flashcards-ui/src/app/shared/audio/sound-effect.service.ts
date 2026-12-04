import { inject, Injectable } from '@angular/core';
import { StudyPreferencesService } from '../../features/study/services/study-preferences/study-preferences.service';

@Injectable({
  providedIn: 'root',
})
export class SoundEffectService {
  private readonly preferences = inject(StudyPreferencesService);
  private readonly successAudio = new Audio('assets/sounds/success.mp3');

  playSuccess(): void {
    if (!this.preferences.getSuccessSoundEnabled()) {
      return;
    }

    this.successAudio.currentTime = 0;
    void this.successAudio.play().catch(error => {
      console.error('Failed to play success sound: ', error);
    });
  }
}
