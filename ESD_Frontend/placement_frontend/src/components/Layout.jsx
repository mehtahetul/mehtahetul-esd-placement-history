import { Outlet } from 'react-router-dom';
import Navbar from './Navbar';

/** Page frame for every logged-in page: top navigation bar + the current page. */
export default function Layout() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Outlet />
      </main>
    </>
  );
}
