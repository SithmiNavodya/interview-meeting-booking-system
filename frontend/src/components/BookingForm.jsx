import { useEffect, useState } from 'react';
import { createBooking } from '../services/bookingService';

export default function BookingForm({ selectedDate, onBookingCreated }) {
  const [title, setTitle] = useState('');
  const [type, setType] = useState('Interview');
  const [date, setDate] = useState(selectedDate);
  const [startTime, setStartTime] = useState('10:00');
  const [endTime, setEndTime] = useState('10:30');

  const [submitting, setSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [isConflict, setIsConflict] = useState(false);
  const [successMessage, setSuccessMessage] = useState('');

  useEffect(() => {
    setDate(selectedDate);
  }, [selectedDate]);

  function validateForm() {
    if (!title.trim()) {
      return 'Title is required.';
    }
    if (!type) {
      return 'Booking type is required.';
    }
    if (!date) {
      return 'Date is required.';
    }
    if (!startTime || !endTime) {
      return 'Start time and end time are required.';
    }
    if (endTime <= startTime) {
      return 'End time must be later than start time on the same date.';
    }
    return '';
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setErrorMessage('');
    setIsConflict(false);
    setSuccessMessage('');

    const validationError = validateForm();
    if (validationError) {
      setErrorMessage(validationError);
      return;
    }

    setSubmitting(true);
    try {
      const created = await createBooking({
        title: title.trim(),
        type,
        date,
        startTime,
        endTime
      });

      setTitle('');
      setSuccessMessage(`Booked "${created.title}" (${created.type}) for ${date}.`);
      await onBookingCreated(date);
    } catch (err) {
      setIsConflict(err.status === 409);
      setErrorMessage(err.message || 'Unable to create booking.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="card form-card" aria-label="New booking">
      <div className="card-header">
        <div>
          <h2>New Booking</h2>
          <p className="subtitle">Schedule an interview or meeting (Asia/Colombo)</p>
        </div>
      </div>

      <form onSubmit={handleSubmit} noValidate className="booking-form">
        {errorMessage && (
          <div
            className={`alert ${isConflict ? 'alert-conflict' : 'alert-error'}`}
            role="alert"
          >
            <strong>{isConflict ? 'Time Conflict: ' : 'Validation Error: '}</strong>
            {errorMessage}
          </div>
        )}

        {successMessage && (
          <div className="alert alert-success" role="status">
            {successMessage}
          </div>
        )}

        <div className="form-group">
          <label htmlFor="booking-title">Title</label>
          <input
            id="booking-title"
            type="text"
            maxLength={150}
            placeholder="e.g., Senior React Developer Interview"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="booking-type">Type</label>
          <select
            id="booking-type"
            value={type}
            onChange={(e) => setType(e.target.value)}
            required
          >
            <option value="Interview">Interview</option>
            <option value="Meeting">Meeting</option>
          </select>
        </div>

        <div className="form-group">
          <label htmlFor="booking-date">Date</label>
          <input
            id="booking-date"
            type="date"
            value={date}
            onChange={(e) => setDate(e.target.value)}
            required
          />
        </div>

        <div className="form-row">
          <div className="form-group">
            <label htmlFor="booking-start">Start Time</label>
            <input
              id="booking-start"
              type="time"
              value={startTime}
              onChange={(e) => setStartTime(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="booking-end">End Time</label>
            <input
              id="booking-end"
              type="time"
              value={endTime}
              onChange={(e) => setEndTime(e.target.value)}
              required
            />
          </div>
        </div>

        <button type="submit" className="btn-primary" disabled={submitting}>
          {submitting ? 'Booking...' : 'Book Slot'}
        </button>
      </form>
    </section>
  );
}
