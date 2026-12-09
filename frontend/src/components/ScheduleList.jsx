import { formatDisplayDate, formatTimeShort } from '../utils/dateTime';

export default function ScheduleList({
  selectedDate,
  onDateChange,
  onSelectToday,
  bookings,
  loading,
  error
}) {
  return (
    <section className="card schedule-card" aria-label="Daily schedule">
      <div className="card-header">
        <div>
          <h2>Daily Schedule</h2>
          <p className="subtitle">{formatDisplayDate(selectedDate)}</p>
        </div>

        <div className="date-controls">
          <label htmlFor="schedule-date" className="sr-only">
            Select schedule date
          </label>
          <input
            id="schedule-date"
            type="date"
            value={selectedDate}
            onChange={(e) => onDateChange(e.target.value)}
          />
          <button type="button" className="btn-secondary" onClick={onSelectToday}>
            Today
          </button>
        </div>
      </div>

      {error && (
        <div className="alert alert-error" role="alert">
          {error}
        </div>
      )}

      {loading ? (
        <div className="empty-state">
          <p>Loading schedule...</p>
        </div>
      ) : bookings.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon" aria-hidden="true">📅</div>
          <h3>No bookings for this day</h3>
          <p>Select another date or use the form to book an interview or meeting.</p>
        </div>
      ) : (
        <ul className="booking-list">
          {bookings.map((booking) => {
            const typeLower = String(booking.type || '').toLowerCase();
            return (
              <li key={booking.id} className="booking-item">
                <div className="booking-time">
                  <span>{formatTimeShort(booking.startTime)}</span>
                  <span className="time-separator">–</span>
                  <span>{formatTimeShort(booking.endTime)}</span>
                </div>

                <div className="booking-details">
                  <div className="booking-title-row">
                    <h3>{booking.title}</h3>
                    <span className={`badge badge-${typeLower}`}>
                      {booking.type}
                    </span>
                  </div>
                </div>
              </li>
            );
          })}
        </ul>
      )}
    </section>
  );
}
