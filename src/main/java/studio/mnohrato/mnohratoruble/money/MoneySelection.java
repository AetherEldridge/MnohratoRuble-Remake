/*
 * Copyright (C) 2026 Aether Eldridge <https://github.com/AetherEldridge>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package studio.mnohrato.mnohratoruble.money;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Pure calculation of the banknotes used to pay a price.
 * <p>
 * The player may hand over more than the price and receive the difference back as change, so the
 * interesting question is: which combination of the banknotes the player actually owns covers the
 * price with the smallest overpayment? With 12 denominations and at most one "notch" (one note fewer
 * than the largest useful count, or rounding up) per denomination, this can be searched exactly with
 * memoization. The recursive search is deliberately kept separate from Minecraft classes so it can
 * be tested on its own.
 */
public final class MoneySelection
{
	/** All denominations, ascending. */
	public static final int[] DENOMINATIONS = { 1, 2, 5, 10, 20, 50, 100, 200, 500, 1000, 2000, 5000 };
	
	private static final int DENOMINATION_COUNT = DENOMINATIONS.length;
	
	/**
	 * A payment: hand over {@code counts} notes (indexed like {@link #DENOMINATIONS}) worth
	 * {@code paid}, and receive {@code change = paid - price} back.
	 */
	public record Plan( long paid, long change, int[] counts )
	{
	}
	
	private record State( int level, long remaining )
	{
	}
	
	private record Result( long paid, int notes, int[] counts )
	{
	}
	
	/**
	 * @param amount    the amount to pay, must not be negative
	 * @param available how many notes of each denomination the player owns
	 * @return a plan covering {@code amount}, or {@code null} when the player cannot afford it
	 */
	@Nullable
	public static Plan plan( long amount, int[] available )
	{
		if( amount < 0 ) return null;
		if( available.length != DENOMINATION_COUNT ) throw new IllegalArgumentException( "available must contain one count per denomination" );
		if( amount == 0 ) return new Plan( 0, 0, new int[ DENOMINATION_COUNT ] );
		
		long totalAvailable = 0;
		for( int i = 0; i < DENOMINATION_COUNT; i++ ) totalAvailable += ( long )available[ i ] * DENOMINATIONS[ i ];
		if( totalAvailable < amount ) return null;
		
		Result result = search( DENOMINATION_COUNT - 1, amount, available, new HashMap<>( ) );
		if( result == null ) return null;
		
		return new Plan( result.paid, result.paid - amount, result.counts.clone( ) );
	}
	
	@Nullable
	private static Result search( int level, long remaining, int[] available, Map< State, Result > memo )
	{
		if( remaining <= 0 ) return new Result( 0, 0, new int[ DENOMINATION_COUNT ] );
		if( level < 0 ) return null;
		
		State state = new State( level, remaining );
		if( memo.containsKey( state ) ) return memo.get( state );
		
		int denomination = DENOMINATIONS[ level ];
		int count = available[ level ];
		Result best = null;
		
		// Round this level up and pay with notes of this denomination only.
		long roundedUp = ( remaining + denomination - 1 ) / denomination;
		if( roundedUp <= count )
		{
			int[] counts = new int[ DENOMINATION_COUNT ];
			counts[ level ] = ( int )roundedUp;
			best = new Result( roundedUp * denomination, ( int )roundedUp, counts );
		}
		
		// Use as many notes of this denomination as possible without exceeding the remainder,
		// and also try one note fewer. The latter is what lets a larger note be dropped in favour
		// of a combination of smaller notes.
		long maximum = Math.min( count, remaining / denomination );
		for( long used = maximum; used >= maximum - 1 && used >= 0; used-- )
		{
			Result lower = search( level - 1, remaining - used * denomination, available, memo );
			if( lower == null ) continue;
			
			int[] counts = lower.counts.clone( );
			counts[ level ] = ( int )used;
			Result candidate = new Result( used * denomination + lower.paid, ( int )used + lower.notes, counts );
			
			if( best == null || candidate.paid < best.paid || candidate.paid == best.paid && candidate.notes < best.notes ) best = candidate;
		}
		
		memo.put( state, best );
		return best;
	}
	
	public static int indexOf( int value )
	{
		int index = Arrays.binarySearch( DENOMINATIONS, value );
		return index >= 0 ? index : -1;
	}
}
