package org.sigilaris.core.application.feature.log.transactions

import cats.Eq
import org.sigilaris.core.application.feature.accounts.domain.{KeyId20, KeyInfo}
import org.sigilaris.core.application.state.Entry
import org.sigilaris.core.application.transactions.{Tx, TxEnvelope}
import org.sigilaris.core.codec.byte.{ByteDecoder, ByteEncoder, DecodeResult}
import org.sigilaris.core.crypto.{Hash, Recover}
import org.sigilaris.core.datatype.Utf8
import org.sigilaris.core.failure.DecodeFailure
import scodec.bits.ByteVector

final case class Log(envelope: TxEnvelope) extends Tx {
  type Reads = Log.ReadsSchema
  type Writes = EmptyTuple
  type Result = Unit
  type Event = Nothing
}

object Log {
  type ReadsSchema = Entry["nameKey", (Utf8, KeyId20), KeyInfo] *: EmptyTuple

  given Eq[Log] = Eq.fromUniversalEquals

  given Hash[Log] = Hash.build[Log]

  given Recover[Log] = Recover.build[Log]

  private val prefix: ByteVector =
    ByteVector(0x81.toByte, 0x00.toByte) ++
      ByteEncoder[Utf8].encode(Utf8("sigilaris.log.v1"))

  given ByteEncoder[Log] with {
    def encode(log: Log): ByteVector = prefix ++ ByteEncoder[TxEnvelope].encode(log.envelope)
  }

  given ByteDecoder[Log] with {
    def decode(bytes: ByteVector): Either[DecodeFailure, DecodeResult[Log]] =
      if !bytes.startsWith(prefix) then Left[DecodeFailure, DecodeResult[Log]](DecodeFailure("Invalid Log domain"))
      else {
        val remainder = bytes.drop(prefix.size)
        ByteDecoder[TxEnvelope].decode(remainder).map { result =>
          DecodeResult(Log(result.value), result.remainder)
        }
      }
  }
}
