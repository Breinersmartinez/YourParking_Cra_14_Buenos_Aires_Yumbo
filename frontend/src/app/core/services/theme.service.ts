import { Injectable, OnDestroy } from '@angular/core';

const THEME_KEY = 'yourparking-theme';

@Injectable({ providedIn: 'root' })
export class ThemeService implements OnDestroy {
  isDark = true;
  private media: MediaQueryList | null = null;
  private listener: (e: MediaQueryListEvent) => void = () => {};

  constructor() {
    const saved = localStorage.getItem(THEME_KEY);
    const prefersLight = window.matchMedia('(prefers-color-scheme: light)').matches;
    const dark = saved
      ? saved !== 'light'
      : !prefersLight;
    this.isDark = dark;
    this.apply();
    if (!saved && window.matchMedia) {
      this.media = window.matchMedia('(prefers-color-scheme: light)');
      this.listener = (e) => {
        if (!localStorage.getItem(THEME_KEY)) {
          this.isDark = !e.matches;
          this.apply();
        }
      };
      this.media.addEventListener('change', this.listener);
    }
  }

  toggle(): void {
    this.isDark = !this.isDark;
    localStorage.setItem(THEME_KEY, this.isDark ? 'dark' : 'light');
    this.apply();
  }

  private apply(): void {
    document.documentElement.setAttribute(
      'data-theme',
      this.isDark ? 'dark' : 'light',
    );
  }

  ngOnDestroy(): void {
    this.media?.removeEventListener('change', this.listener);
  }
}