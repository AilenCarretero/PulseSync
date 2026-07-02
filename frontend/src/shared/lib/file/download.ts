/**
 * Dispara la descarga de un Blob como archivo desde el navegador.
 *
 * Se usa principalmente para los PDFs de estudios: la API los devuelve como
 * `Blob` (ver `http.download`) y esta función arma un anchor temporal con
 * un object URL para forzar la descarga con el nombre indicado, liberando
 * el URL una vez que el browser inició la transferencia.
 */
export function descargarBlob(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  // Liberamos el object URL después de que el browser inició la descarga.
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
