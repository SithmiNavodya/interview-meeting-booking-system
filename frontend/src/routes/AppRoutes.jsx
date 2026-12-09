import { Navigate, Route, Routes } from 'react-router-dom';
import DailySchedulePage from '../pages/DailySchedulePage';

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<DailySchedulePage />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
