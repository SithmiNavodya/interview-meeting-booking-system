import { useCallback, useEffect, useState } from 'react';
import BookingForm from '../components/BookingForm';
import ScheduleList from '../components/ScheduleList';
import { fetchBookingsByDate } from '../services/bookingService';
import { APP_TIMEZONE, getTodayInColombo } from '../utils/dateTime';

export default function DailySchedulePage() {
  const [selectedDate, setSelectedDate] = useState(() => getTodayInColombo());
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');

  const loadSchedule = useCallback(async (dateToLoad) => {
    setLoading(true);
    setLoadError('');
    try {
      const data = await fetchBookingsByDate(dateToLoad);
      setBookings(data);
    } catch (err) {
      setLoadError(err.message || 'Failed to load daily schedule.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadSchedule(selectedDate);
  }, [selectedDate, loadSchedule]);

  async function handleBookingCreated(bookedDate) {
    if (bookedDate !== selectedDate) {
      setSelectedDate(bookedDate);
    } else {
      await loadSchedule(selectedDate);
    }
  }

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="header-inner">
          <div>
            <h1>Interview &amp; Meeting Slot Booking</h1>
          </div>
          <div className="timezone-pill" title="Shared schedule timezone">
            Timezone: <strong>{APP_TIMEZONE}</strong>
          </div>
        </div>
      </header>

      <main className="main-grid">
        <ScheduleList
          selectedDate={selectedDate}
          onDateChange={(newDate) => newDate && setSelectedDate(newDate)}
          onSelectToday={() => setSelectedDate(getTodayInColombo())}
          bookings={bookings}
          loading={loading}
          error={loadError}
        />

        <BookingForm
          selectedDate={selectedDate}
          onBookingCreated={handleBookingCreated}
        />
      </main>
    </div>
  );
}
