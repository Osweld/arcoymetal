/**
 * Devuelve la fecha local en formato ISO YYYY-MM-DD (sin conversión a UTC),
 * evitando el salto al día siguiente en zonas horarias negativas como UTC-6.
 */
export function getLocalIsoDate(date: Date = new Date()): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}
