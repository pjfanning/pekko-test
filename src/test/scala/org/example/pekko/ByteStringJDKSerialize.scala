package org.example.pekko

import org.apache.pekko.util.ByteString
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import java.io.File

class ByteStringJDKSerialize extends AnyWordSpec with Matchers {

  "ByteString" should {
    "serialize ByteString1C" in {
      val byteString = ByteString("Hello, World!")
      val bos = new java.io.ByteArrayOutputStream()
      val oos = new java.io.ObjectOutputStream(bos)
      oos.writeObject(byteString)
      oos.flush()
      val bytes = bos.toByteArray
      oos.close()
      val file = new File("bytestring-compact-serialized.bin")
      val fos = new java.io.FileOutputStream(file)
      try {
        fos.write(bytes)
        fos.flush()
      } finally {
        fos.close()
      }
    }
    "serialize ByteString1" in {
      val str = "Hello, World!"
      val input = str.getBytes("UTF-8")
      val byteString = ByteString.fromArray(input, 7, 5)
      val bos = new java.io.ByteArrayOutputStream()
      val oos = new java.io.ObjectOutputStream(bos)
      oos.writeObject(byteString)
      oos.flush()
      val bytes = bos.toByteArray
      oos.close()
      val file = new File("bytestring1-serialized.bin")
      val fos = new java.io.FileOutputStream(file)
      try {
        fos.write(bytes)
        fos.flush()
      } finally {
        fos.close()
      }
    }
    "serialize ByteStrings" in {
      val byteString = ByteString("Hello, ") ++ ByteString("World!")
      val bos = new java.io.ByteArrayOutputStream()
      val oos = new java.io.ObjectOutputStream(bos)
      oos.writeObject(byteString)
      oos.flush()
      val bytes = bos.toByteArray
      oos.close()
      val file = new File("bytestrings-serialized.bin")
      val fos = new java.io.FileOutputStream(file)
      try {
        fos.write(bytes)
        fos.flush()
      } finally {
        fos.close()
      }
    }
  }
}
