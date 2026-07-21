import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import { STORAGE_KEYS } from '@config';
import type { Showtime, Seat, Movie } from '../types';

interface Combo {
  id: number;
  name: string;
  price: number;
  quantity: number;
}

interface BookingState {
  selectedMovie: Movie | null;
  selectedShowtime: Showtime | null;

  selectedSeats: Seat[];
  seatsTotal: number;

  selectedCombos: Combo[];
  combosTotal: number;

  totalPrice: number;

  bookingStartTime: number | null;
  bookingExpiry: number | null;

  setMovie: (movie: Movie) => void;
  setShowtime: (showtime: Showtime) => void;

  addSeat: (seat: Seat) => void;
  removeSeat: (seatId: string) => void;
  toggleSeat: (seat: Seat) => void;
  clearSeats: () => void;
  isSeatSelected: (seatId: string) => boolean;

  addCombo: (combo: Omit<Combo, 'quantity'>) => void;
  removeCombo: (comboId: number) => void;
  updateComboQuantity: (comboId: number, quantity: number) => void;
  clearCombos: () => void;

  calculateSeatsTotal: () => number;
  calculateCombosTotal: () => number;
  calculateTotalPrice: () => number;

  startBookingTimer: () => void;
  isBookingExpired: () => boolean;
  getRemainingTime: () => number;

  clearBooking: () => void;

  isReadyForPayment: () => boolean;

  getBookingData: () => {
    showtime: Showtime | null;
    seats: Seat[];
    movie: Movie | null;
    totalPrice: number;
  };
}

export const useBookingStore = create<BookingState>()(
  persist(
    (set, get) => ({
      selectedMovie: null,
      selectedShowtime: null,
      selectedSeats: [],
      seatsTotal: 0,
      selectedCombos: [],
      combosTotal: 0,
      totalPrice: 0,
      bookingStartTime: null,
      bookingExpiry: null,

      setMovie: (movie) => set({ selectedMovie: movie }),

      setShowtime: (showtime) => {
        set({
          selectedShowtime: showtime,
          selectedSeats: [],
          seatsTotal: 0,
        });
        get().startBookingTimer();
      },

      addSeat: (seat) => {
        const { selectedSeats } = get();
        if (!selectedSeats.find(s => s.id === seat.id)) {
          const newSeats = [...selectedSeats, seat];
          const seatsTotal = newSeats.reduce((sum, s) => sum + (s.price || 0), 0);
          const totalPrice = seatsTotal + get().calculateCombosTotal();
          set({
            selectedSeats: newSeats,
            seatsTotal,
            totalPrice
          });
        }
      },

      removeSeat: (seatId) => {
        const newSeats = get().selectedSeats.filter(s => s.id !== seatId);
        set({
          selectedSeats: newSeats,
          seatsTotal: get().calculateSeatsTotal(),
          totalPrice: get().calculateTotalPrice()
        });
      },

      toggleSeat: (seat) => {
        const exists = get().selectedSeats.find(s => s.id === seat.id);
        if (exists) {
          get().removeSeat(seat.id);
        } else {
          get().addSeat(seat);
        }
      },

      clearSeats: () => set({
        selectedSeats: [],
        seatsTotal: 0,
        totalPrice: get().calculateTotalPrice()
      }),

      isSeatSelected: (seatId) => {
        return !!get().selectedSeats.find(s => s.id === seatId);
      },
      addCombo: (combo) => {
        const { selectedCombos } = get();
        const existing = selectedCombos.find(c => c.id === combo.id);

        if (existing) {
          get().updateComboQuantity(combo.id, existing.quantity + 1);
        } else {
          const newCombos = [...selectedCombos, { ...combo, quantity: 1 }];
          set({
            selectedCombos: newCombos,
            combosTotal: get().calculateCombosTotal(),
            totalPrice: get().calculateTotalPrice()
          });
        }
      },

      removeCombo: (comboId) => {
        const newCombos = get().selectedCombos.filter(c => c.id !== comboId);
        set({
          selectedCombos: newCombos,
          combosTotal: get().calculateCombosTotal(),
          totalPrice: get().calculateTotalPrice()
        });
      },

      updateComboQuantity: (comboId, quantity) => {
        if (quantity <= 0) {
          get().removeCombo(comboId);
          return;
        }

        const newCombos = get().selectedCombos.map(c =>
          c.id === comboId ? { ...c, quantity } : c
        );
        set({
          selectedCombos: newCombos,
          combosTotal: get().calculateCombosTotal(),
          totalPrice: get().calculateTotalPrice()
        });
      },

      clearCombos: () => set({
        selectedCombos: [],
        combosTotal: 0,
        totalPrice: get().calculateTotalPrice()
      }),

      calculateSeatsTotal: () => {
        return get().selectedSeats.reduce((sum, seat) => sum + seat.price, 0);
      },

      calculateCombosTotal: () => {
        return get().selectedCombos.reduce(
          (sum, combo) => sum + (combo.price * combo.quantity),
          0
        );
      },

      calculateTotalPrice: () => {
        return get().calculateSeatsTotal() + get().calculateCombosTotal();
      },

      startBookingTimer: () => {
        const now = Date.now();
        const expiry = now + (10 * 60 * 1000);
        set({
          bookingStartTime: now,
          bookingExpiry: expiry
        });
      },

      isBookingExpired: () => {
        const { bookingExpiry } = get();
        if (!bookingExpiry) return false;
        return Date.now() > bookingExpiry;
      },

      getRemainingTime: () => {
        const { bookingExpiry } = get();
        if (!bookingExpiry) return 0;
        const remaining = bookingExpiry - Date.now();
        return remaining > 0 ? remaining : 0;
      },

      clearBooking: () => set({
        selectedMovie: null,
        selectedShowtime: null,
        selectedSeats: [],
        seatsTotal: 0,
        selectedCombos: [],
        combosTotal: 0,
        totalPrice: 0,
        bookingStartTime: null,
        bookingExpiry: null,
      }),

      isReadyForPayment: () => {
        const { selectedShowtime, selectedSeats, bookingExpiry } = get();

        if (!selectedShowtime)
          return false;
        if (selectedSeats.length === 0)
          return false;
        if (bookingExpiry && Date.now() > bookingExpiry)
          return false;

        return true;
      },

      getBookingData: () => {
        const state = get();
        // Always recalculate totalPrice from seats to ensure accuracy
        const seatsTotal = state.selectedSeats.reduce((sum, seat) => sum + (seat.price || 0), 0);
        const combosTotal = state.selectedCombos.reduce((sum, combo) => sum + (combo.price * combo.quantity), 0);
        const calculatedTotal = seatsTotal + combosTotal;

        return {
          showtime: state.selectedShowtime,
          seats: state.selectedSeats,
          movie: state.selectedMovie,
          totalPrice: calculatedTotal,
        };
      },
    }),
    {
      name: STORAGE_KEYS.BOOKING_DRAFT,
      partialize: (state) => ({
        selectedMovie: state.selectedMovie,
        selectedShowtime: state.selectedShowtime,
        selectedSeats: state.selectedSeats,
        selectedCombos: state.selectedCombos,
        bookingStartTime: state.bookingStartTime,
        bookingExpiry: state.bookingExpiry,
      }),
    }
  )
);
