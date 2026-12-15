import { AbstractControl, ValidationErrors, ValidatorFn } from "@angular/forms";

export const youtubeUrlValidator: ValidatorFn = (
    control: AbstractControl
): ValidationErrors | null => {
    const value = control.value?.trim();

    if (!value) {
        return null;
    }

    try {
        const url = new URL(value);
        const hostname = url.hostname.toLowerCase();

        const validHosts = [
            'youtube.com',
            'www.youtube.com',
            'm.youtube.com',
            'youtu.be',
            'www.youtube-nocookie.com'
        ];

        if (!validHosts.includes(hostname)) {
            return { invalidYoutubeUrl: true }
        }

        const hasVideoId = hostname === 'youtu.be'
        ? url.pathname.length > 1
        : !!url.searchParams.get('v') ||
          /^\/(shorts|embed)\/[^/]+/.test(url.pathname);

        return hasVideoId ? null : { invalidYoutubeUrl: true };
    } catch {
        return { invalidYoutubeUrl: true };
    }
}