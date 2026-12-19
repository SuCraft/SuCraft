package nl.martijnmuijsers.regularbackups;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;

@Value
public class BackupRegularity {

	public static final BackupRegularity RECOMMENDED = new BackupRegularity(new IntervalBackAmount[] {
			//IntervalBackAmount.hours(24 * 2),
			IntervalBackAmount.days(20),
			IntervalBackAmount.weeks(10),
			IntervalBackAmount.months(12 * 100),
			IntervalBackAmount.years(1000)
	});

	@Value@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
	public static class IntervalBackAmount {

		int intervalHours;
		int backAmount;

		/**
		 * 1 hour is currently the base unit used and therefore the smallest unit possible
		 */
		public static IntervalBackAmount hours(int intervalHours, int backAmount) {
			return new IntervalBackAmount(intervalHours, backAmount);
		}

		public static IntervalBackAmount hours(int backAmount) {
			return hours(1, backAmount);
		}

		/**
		 * 1 day = 24 hours
		 */
		public static IntervalBackAmount days(int intervalDays, int backAmount) {
			return hours(intervalDays * 24, backAmount);
		}

		public static IntervalBackAmount days(int backAmount) {
			return days(1, backAmount);
		}

		/**
		 * 1 week = 7 days
		 */
		public static IntervalBackAmount weeks(int intervalWeeks, int backAmount) {
			return days(intervalWeeks * 7, backAmount);
		}

		public static IntervalBackAmount weeks(int backAmount) {
			return weeks(1, backAmount);
		}

		/**
		 * 1 month 28 days, the length of February, the shortest month)
		 */
		public static IntervalBackAmount months(int intervalMonths, int backAmount) {
			return days(intervalMonths * 28, backAmount);
		}

		public static IntervalBackAmount months(int backAmount) {
			return months(1, backAmount);
		}

		/**
		 * 1 year = 365 days, the length of the shortest year
		 */
		public static IntervalBackAmount years(int intervalYears, int backAmount) {
			return days(intervalYears * 365, backAmount);
		}

		public static IntervalBackAmount years(int backAmount) {
			return years(1, backAmount);
		}

	}

	IntervalBackAmount[] intervalBackAmounts;

}
