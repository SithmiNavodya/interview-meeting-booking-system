export const APP_TIMEZONE = import.meta.env.VITE_APP_TIMEZONE || 'Asia/Colombo';

/**
 * Returns today's date (YYYY-MM-DD) in the Asia/Colombo timezone.
 */
export function getTodayInColombo() {
  return new Intl.DateTimeFormat('en-CA', {
    timeZone: APP_TIMEZONE,
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  }).format(new Date());
}

/**
 * Formats YYYY-MM-DD as a readable date label in Asia/Colombo.
 */
export function formatDisplayDate(dateString) {
  if (!dateString) return '';
  const [year, month, day] = dateString.split('-').map(Number);
  const utcDate = new Date(Date.UTC(year, month - 1, day, 12, 0, 0));
  return new Intl.DateTimeFormat('en-US', {
    timeZone: APP_TIMEZONE,
    weekday: 'long',
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  }).format(utcDate);
}

/**
 * Formats HH:mm:ss or HH:mm into HH:mm (24-hour) for clear schedule display.
 */
export function formatTimeShort(timeString) {
  if (!timeString) return '';
  return timeString.slice(0, 5);
}
