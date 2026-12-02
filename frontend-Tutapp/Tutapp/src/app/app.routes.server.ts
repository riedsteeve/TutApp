import { RenderMode, ServerRoute } from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [
  {
    path: '',
    renderMode: RenderMode.Prerender
  },
  // Le serveur ne sait pas qui est connecté : ces pages se rendent dans le navigateur
  {
    path: '**',
    renderMode: RenderMode.Client
  }
];
