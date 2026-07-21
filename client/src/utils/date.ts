import dayjs from "dayjs";
import 'dayjs/locale/vi';
import relativeTime from 'dayjs/plugin/relativeTime';
import { DATE_FORMAT } from "@config";

dayjs.extend(relativeTime);
dayjs.locale('vi');

type DateType = string | Date | dayjs.Dayjs;

export const formatDate = (date: DateType, format: string = DATE_FORMAT.DISPLAY): string => {
    if (!date) return '';
    return dayjs(date).format(format);
}

export const formatDateTime = (date: DateType): string => {
  return formatDate(date, DATE_FORMAT.DISPLAY_WITH_TIME);
};

export const formatTime = (date: DateType): string => {
  return formatDate(date, DATE_FORMAT.TIME);
};

export const getRelativeTime = (date: DateType): string => {
  return dayjs(date).fromNow();
};

export const isToday = (date: DateType): boolean => {
  return dayjs(date).isSame(dayjs(), 'day');
};

export const isPast = (date: DateType): boolean => {
  return dayjs(date).isBefore(dayjs());
};

export const isFuture = (date: DateType): boolean => {
  return dayjs(date).isAfter(dayjs());
};

export const getDaysBetween = (start: DateType, end: DateType): number => {
  return dayjs(end).diff(dayjs(start), 'day');
};