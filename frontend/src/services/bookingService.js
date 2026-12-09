const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

async function parseErrorResponse(response) {
  let body = null;
  try {
    body = await response.json();
  } catch {
    // Non-JSON fallback
  }
  const error = new Error(body?.message || `Request failed with status ${response.status}`);
  error.status = response.status;
  error.fieldErrors = body?.fieldErrors || null;
  return error;
}

/**
 * Fetches all bookings for a given date (YYYY-MM-DD) ordered by start time.
 */
export async function fetchBookingsByDate(date) {
  const params = new URLSearchParams({ date });
  const response = await fetch(`${API_BASE_URL}/bookings?${params.toString()}`);
  if (!response.ok) {
    throw await parseErrorResponse(response);
  }
  return response.json();
}

/**
 * Creates a new interview or meeting booking.
 */
export async function createBooking(payload) {
  const response = await fetch(`${API_BASE_URL}/bookings`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (!response.ok) {
    throw await parseErrorResponse(response);
  }
  return response.json();
}
