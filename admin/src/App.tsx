import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import Pipeline from './pages/Pipeline';
import Preview from './pages/Preview';

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/pipeline" replace />} />
        <Route path="/pipeline" element={<Pipeline />} />
        <Route path="/preview" element={<Preview />} />
      </Routes>
    </BrowserRouter>
  );
}
