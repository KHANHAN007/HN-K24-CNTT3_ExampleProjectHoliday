import { APP_CONFIG } from '@config';

export const formatCurrency = (amount: number): string => {
  if (!amount && amount !== 0) return '';
  return new Intl.NumberFormat(APP_CONFIG.LOCALE, {
    style: 'currency',
    currency: APP_CONFIG.CURRENCY,
  }).format(amount);
};

export const formatNumber = (number: number): string => {
  if (!number && number !== 0) return '';

  return new Intl.NumberFormat(APP_CONFIG.LOCALE).format(number);
};

export const parseCurrency = (currencyString: string): number => {
  if (!currencyString) return 0;
  return parseFloat(currencyString.replace(/[^\d.-]/g, ''));
};
