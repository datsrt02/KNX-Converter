package com.example

import com.example.data.KnxConverter
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testKnxToHex() {
    // Test normal conversion
    assertEquals("0B0A", KnxConverter.knxToHex(1, 3, 10))
    
    // Test min bounds
    assertEquals("0000", KnxConverter.knxToHex(0, 0, 0))
    
    // Test max bounds
    assertEquals("7FFF", KnxConverter.knxToHex(15, 7, 255))
    assertEquals("FFFF", KnxConverter.knxToHex(31, 7, 255))
    
    // Test clipping of out-of-bound inputs
    assertEquals("FFFF", KnxConverter.knxToHex(35, 9, 300))
  }

  @Test
  fun testHexToKnx() {
    // Test normal conversion
    val result1 = KnxConverter.hexToKnx("0B0A")
    assertNotNull(result1)
    assertEquals(1, result1!!.first)
    assertEquals(3, result1.second)
    assertEquals(10, result1.third)

    // Test input with brackets and mixed cases
    val result2 = KnxConverter.hexToKnx("[0b0a]")
    assertNotNull(result2)
    assertEquals(1, result2!!.first)
    assertEquals(3, result2.second)
    assertEquals(10, result2.third)

    // Test padding of short inputs
    val result3 = KnxConverter.hexToKnx("A") // pads to "000A"
    assertNotNull(result3)
    assertEquals(0, result3!!.first)
    assertEquals(0, result3.second)
    assertEquals(10, result3.third)

    // Test invalid characters
    assertNull(KnxConverter.hexToKnx("0B0G"))
    
    // Test too long
    assertNull(KnxConverter.hexToKnx("12345"))
  }
}
