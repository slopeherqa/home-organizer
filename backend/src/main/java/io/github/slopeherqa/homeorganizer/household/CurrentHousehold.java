package io.github.slopeherqa.homeorganizer.household;

import org.springframework.stereotype.Component;

/**
 * Tells the rest of the application which household the current request belongs to.
 * <p>
 * For now there is only one household, created by the V1 migration. When profiles
 * arrive, the household will be resolved from the device's profile here, without
 * changing the modules that use this class.
 */
@Component
public class CurrentHousehold {

	private static final long DEFAULT_HOUSEHOLD_ID = 1L;

	public Long getId() {
		return DEFAULT_HOUSEHOLD_ID;
	}

}
