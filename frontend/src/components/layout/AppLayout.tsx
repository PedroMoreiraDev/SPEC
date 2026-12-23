import React from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { Navbar } from './Navbar';
import { PageTransition } from '../cinema/MotionPrimitives';

export const AppLayout: React.FC = () => {
  const location = useLocation();

  return (
    <div className="relative min-h-[100dvh] flex flex-col bg-[#F6F3EC] dark:bg-[#070E0B] text-[#14251E] dark:text-[#F4F5F0] transition-colors duration-300">
      <Navbar />
      <main className="flex-1 relative z-10">
        <PageTransition key={location.pathname}>
          <Outlet />
        </PageTransition>
      </main>
    </div>
  );
};
