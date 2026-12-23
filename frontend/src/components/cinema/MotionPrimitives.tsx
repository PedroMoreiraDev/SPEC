import React, { useRef } from 'react';
import {
  motion,
  useMotionValue,
  useSpring,
  useMotionTemplate,
} from 'motion/react';

/**
 * Fundo Atmosférico Noir Cinematográfico (luz ambiente viva + película 35mm sutil).
 * Renderiza fora do fluxo (pointer-events-none) sem bloquear interações.
 */
export const CinemaBackdrop: React.FC = () => {
  return (
    <div className="pointer-events-none fixed inset-0 -z-10 overflow-hidden" aria-hidden="true">
      {/* Glow Esmeralda Superior Esquerdo */}
      <div
        className="absolute -top-40 -left-32 h-[540px] w-[540px] rounded-full opacity-25 dark:opacity-35 blur-[130px] animate-auraDrift"
        style={{
          background: 'radial-gradient(circle, rgba(45, 122, 94, 0.55) 0%, rgba(14, 26, 21, 0) 70%)',
        }}
      />
      {/* Glow Latão/Âmbar Quente Inferior Direito */}
      <div
        className="absolute -bottom-48 -right-32 h-[520px] w-[520px] rounded-full opacity-15 dark:opacity-25 blur-[140px] animate-auraDrift"
        style={{
          animationDelay: '-7s',
          background: 'radial-gradient(circle, rgba(229, 169, 60, 0.42) 0%, rgba(7, 14, 11, 0) 72%)',
        }}
      />
      {/* Película Sutil de Grão 35mm */}
      <div className="cinema-grain absolute inset-0 opacity-[0.025] dark:opacity-[0.045] mix-blend-overlay" />
    </div>
  );
};

interface CinemaRevealProps {
  children: React.ReactNode;
  delay?: number;
  className?: string;
  y?: number;
}

/**
 * Entrada cinética escalonada (Motion 9/10) com spring e blur-to-sharp.
 */
export const CinemaReveal: React.FC<CinemaRevealProps> = ({
  children,
  delay = 0,
  className = '',
  y = 24,
}) => {
  return (
    <motion.div
      initial={{ opacity: 0, y, filter: 'blur(6px)' }}
      whileInView={{ opacity: 1, y: 0, filter: 'blur(0px)' }}
      viewport={{ once: true, amount: 0.12 }}
      transition={{
        duration: 0.72,
        delay,
        ease: [0.22, 1, 0.36, 1],
      }}
      className={className}
    >
      {children}
    </motion.div>
  );
};

interface TiltSpotlightCardProps {
  children: React.ReactNode;
  className?: string;
  glowColor?: 'brass' | 'emerald' | 'ocean';
  maxTilt?: number;
  onClick?: () => void;
}

/**
 * Card Cinematográfico com inclinação 3D física e borda spotlight dinâmica sob o cursor.
 * Usa exclusivamente useMotionValue/useSpring para zero re-renders do React.
 */
export const TiltSpotlightCard: React.FC<TiltSpotlightCardProps> = ({
  children,
  className = '',
  glowColor = 'brass',
  maxTilt = 6,
  onClick,
}) => {
  const ref = useRef<HTMLDivElement>(null);
  const mouseX = useMotionValue(-300);
  const mouseY = useMotionValue(-300);
  const rotateXRaw = useMotionValue(0);
  const rotateYRaw = useMotionValue(0);

  const rotateX = useSpring(rotateXRaw, { stiffness: 260, damping: 24 });
  const rotateY = useSpring(rotateYRaw, { stiffness: 260, damping: 24 });

  const glowRgba =
    glowColor === 'emerald'
      ? 'rgba(55, 148, 114, 0.24)'
      : glowColor === 'ocean'
        ? 'rgba(58, 124, 165, 0.24)'
        : 'rgba(229, 169, 60, 0.24)';

  const spotlightBg = useMotionTemplate`radial-gradient(280px circle at ${mouseX}px ${mouseY}px, ${glowRgba}, transparent 72%)`;

  const handleMouseMove = (e: React.MouseEvent<HTMLDivElement>) => {
    if (!ref.current) return;
    const rect = ref.current.getBoundingClientRect();
    const x = e.clientX - rect.left;
    const y = e.clientY - rect.top;
    mouseX.set(x);
    mouseY.set(y);

    const px = x / rect.width - 0.5;
    const py = y / rect.height - 0.5;
    rotateXRaw.set(-py * maxTilt * 2);
    rotateYRaw.set(px * maxTilt * 2);
  };

  const handleMouseLeave = () => {
    mouseX.set(-300);
    mouseY.set(-300);
    rotateXRaw.set(0);
    rotateYRaw.set(0);
  };

  return (
    <div style={{ perspective: 1000 }} className="h-full">
      <motion.div
        ref={ref}
        onMouseMove={handleMouseMove}
        onMouseLeave={handleMouseLeave}
        onClick={onClick}
        style={{ rotateX, rotateY, transformStyle: 'preserve-3d' }}
        whileHover={{ y: -4 }}
        transition={{ type: 'spring', stiffness: 320, damping: 26 }}
        className={`relative overflow-hidden rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white/90 dark:bg-[#0E1A15]/90 backdrop-blur-md shadow-[0_18px_45px_-24px_rgba(0,0,0,0.22)] dark:shadow-[0_24px_60px_-24px_rgba(0,0,0,0.85)] transition-colors duration-300 ${className}`}
      >
        <motion.div
          className="pointer-events-none absolute inset-0 z-10 transition-opacity duration-300"
          style={{ background: spotlightBg }}
        />
        <div className="relative z-20 h-full">{children}</div>
      </motion.div>
    </div>
  );
};

interface MagneticButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  children: React.ReactNode;
  strength?: number;
}

/**
 * Botão Magnético com atração física suave ao cursor e retorno elástico.
 */
export const MagneticButton: React.FC<MagneticButtonProps> = ({
  children,
  className = '',
  strength = 0.24,
  ...rest
}) => {
  const ref = useRef<HTMLButtonElement>(null);
  const xRaw = useMotionValue(0);
  const yRaw = useMotionValue(0);
  const x = useSpring(xRaw, { stiffness: 300, damping: 20 });
  const y = useSpring(yRaw, { stiffness: 300, damping: 20 });

  const handleMouseMove = (e: React.MouseEvent<HTMLButtonElement>) => {
    if (!ref.current) return;
    const rect = ref.current.getBoundingClientRect();
    xRaw.set((e.clientX - rect.left - rect.width / 2) * strength);
    yRaw.set((e.clientY - rect.top - rect.height / 2) * strength);
  };

  const handleMouseLeave = () => {
    xRaw.set(0);
    yRaw.set(0);
  };

  return (
    <motion.button
      ref={ref}
      style={{ x, y }}
      whileTap={{ scale: 0.97 }}
      onMouseMove={handleMouseMove}
      onMouseLeave={handleMouseLeave}
      className={className}
      {...(rest as any)}
    >
      {children}
    </motion.button>
  );
};

/**
 * Wrapper cinematográfico de entrada de página.
 */
export const PageTransition: React.FC<{ children: React.ReactNode; className?: string }> = ({
  children,
  className = '',
}) => {
  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.4, ease: [0.22, 1, 0.36, 1] }}
      className={className}
    >
      {children}
    </motion.div>
  );
};
