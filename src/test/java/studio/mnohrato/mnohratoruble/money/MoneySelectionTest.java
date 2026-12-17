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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoneySelectionTest
{
	private static int[] counts( int... values )
	{
		int[] counts = new int[ MoneySelection.DENOMINATIONS.length ];
		System.arraycopy( values, 0, counts, 0, values.length );
		return counts;
	}
	
	@Test
	public void exactPaymentUsesAvailableSmallNotes( )
	{
		// three 2-notes and one 5-note; 5 + 2 would overpay, 2 + 2 + 2 is exact
		MoneySelection.Plan plan = MoneySelection.plan( 6, counts( 0, 3, 1 ) );
		assertNotNull( plan );
		assertEquals( 6, plan.paid( ) );
		assertEquals( 0, plan.change( ) );
		assertEquals( 3, plan.counts( )[ 1 ] );
		assertEquals( 0, plan.counts( )[ 2 ] );
	}
	
	@Test
	public void limitedHighNotesCanBeSkipped( )
	{
		// two 5-notes and seven 2-notes; 5 + 5 + 2 + 2 + 2 + 2 would overpay, 5 + seven 2s is exact
		MoneySelection.Plan plan = MoneySelection.plan( 19, counts( 0, 7, 2 ) );
		assertNotNull( plan );
		assertEquals( 19, plan.paid( ) );
		assertEquals( 1, plan.counts( )[ 2 ] );
		assertEquals( 7, plan.counts( )[ 1 ] );
	}
	
	@Test
	public void choosesSmallestSingleOverpayingNote( )
	{
		// paying 10 and receiving 6 back beats paying 10 + 2 and receiving 8 back
		MoneySelection.Plan plan = MoneySelection.plan( 4, counts( 0, 1, 0, 1 ) );
		assertNotNull( plan );
		assertEquals( 10, plan.paid( ) );
		assertEquals( 6, plan.change( ) );
		assertEquals( 1, plan.counts( )[ 3 ] );
		assertEquals( 0, plan.counts( )[ 1 ] );
	}
	
	@Test
	public void insufficientFundsReturnsNull( )
	{
		assertNull( MoneySelection.plan( 7, counts( 0, 1 ) ) );
	}
	
	@Test
	public void largeNoteAlwaysCoversWithChange( )
	{
		MoneySelection.Plan plan = MoneySelection.plan( 3, counts( 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 ) );
		assertNotNull( plan );
		assertEquals( 5000, plan.paid( ) );
		assertEquals( 4997, plan.change( ) );
	}
	
	@Test
	public void matchesBruteForceForSmallInventories( )
	{
		int[] limits = { 3, 3, 3, 3, 3, 0, 0, 0, 0, 0, 0, 0 };
		int[] counts = new int[ limits.length ];
		
		while( true )
		{
			int total = 0;
			for( int i = 0; i < counts.length; i++ ) total += counts[ i ] * MoneySelection.DENOMINATIONS[ i ];
			
			for( int amount = 1; amount <= total; amount++ )
			{
				Long expected = bruteForce( amount, counts );
				MoneySelection.Plan plan = MoneySelection.plan( amount, counts );
				
				if( expected == null )
				{
					assertNull( plan, "amount " + amount + " with " + java.util.Arrays.toString( counts ) );
				}
				else
				{
					assertNotNull( plan, "amount " + amount + " with " + java.util.Arrays.toString( counts ) );
					assertEquals( expected.longValue( ), plan.paid( ), "amount " + amount + " with " + java.util.Arrays.toString( counts ) );
					assertEquals( plan.paid( ) - amount, plan.change( ) );
					for( int i = 0; i < counts.length; i++ )
					{
						assertTrue( plan.counts( )[ i ] >= 0 && plan.counts( )[ i ] <= counts[ i ] );
					}
					
					long paidByPlan = 0;
					for( int i = 0; i < counts.length; i++ ) paidByPlan += ( long )plan.counts( )[ i ] * MoneySelection.DENOMINATIONS[ i ];
					assertEquals( plan.paid( ), paidByPlan );
				}
			}
			
			int position = 0;
			while( position < counts.length && counts[ position ] == limits[ position ] )
			{
				counts[ position ] = 0;
				position++;
			}
			if( position == counts.length ) break;
			counts[ position ]++;
		}
	}
	
	private static Long bruteForce( int amount, int[] available )
	{
		int total = 0;
		for( int i = 0; i < available.length; i++ ) total += available[ i ] * MoneySelection.DENOMINATIONS[ i ];
		
		boolean[] reachable = new boolean[ total + 1 ];
		reachable[ 0 ] = true;
		for( int i = 0; i < available.length; i++ )
		{
			int denomination = MoneySelection.DENOMINATIONS[ i ];
			for( int k = 0; k < available[ i ]; k++ )
			{
				for( int sum = total - denomination; sum >= 0; sum-- )
				{
					if( reachable[ sum ] ) reachable[ sum + denomination ] = true;
				}
			}
		}
		
		for( int sum = amount; sum <= total; sum++ )
		{
			if( reachable[ sum ] ) return ( long )sum;
		}
		return null;
	}
}
