/**
 * Le point d'entrée par défaut de stompjs charge la version Node (module 'net'),
 * qui ne peut pas être empaquetée pour le navigateur : on cible le build navigateur.
 */
declare module 'stompjs/lib/stomp.js' {
  import { Client } from 'stompjs';
  export const Stomp: { over(socket: any): Client };
}
