/**
 * sockjs-client référence le `global` de Node, absent du navigateur :
 * sans cet alias, le chargement du module lève « global is not defined ».
 */
(window as unknown as { global: Window }).global = window;
