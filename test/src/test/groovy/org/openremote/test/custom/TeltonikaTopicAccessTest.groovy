package org.openremote.test.custom

import org.apache.activemq.artemis.spi.core.protocol.RemotingConnection
import org.openremote.model.protocol.mqtt.Topic
import org.openremote.model.teltonika.TeltonikaConfigurationAsset
import org.openremote.model.teltonika.TeltonikaModelConfigurationAsset
import org.openremote.model.util.ValueUtil
import spock.lang.Specification
import spock.lang.Unroll
import telematics.teltonika.TeltonikaConfiguration
import telematics.teltonika.TeltonikaMQTTHandler

/**
 * Which topics a connected device may use. Needs no running services, unlike {@link TeltonikaMQTTProtocolTest}.
 */
class TeltonikaTopicAccessTest extends Specification {

    static final String OWN = "358491098808487"
    static final String OTHER = "490154203237518"
    static final String UNLISTED = "356938035643809"

    def handler = new TeltonikaMQTTHandler()

    def setupSpec() {
        // Asset constructors need the asset model
        ValueUtil.initialise(null)
    }

    def setup() {
        useList([OWN, OTHER] as String[])
    }

    private static void useList(String[] imeis, boolean addList = true) {
        def master = new TeltonikaConfigurationAsset("Test configuration").setCheckForImei(true)
        if (addList) master.setWhitelist(imeis)
        def model = new TeltonikaModelConfigurationAsset("Test model").setModelNumber("FMC150")
        TeltonikaConfiguration.setInstance(new TeltonikaConfiguration(master, [model], new Date()))
    }

    def cleanup() {
        TeltonikaConfiguration.setInstance(null)
    }

    private RemotingConnection connection(String clientId) {
        Stub(RemotingConnection) {
            getClientID() >> clientId
            getSubject() >> null
        }
    }

    @Unroll
    def "publish by client #clientId to #topic is allowed: #allowed"() {
        expect:
        handler.checkCanPublish(connection(clientId), null, Topic.parse(topic)) == allowed

        where:
        clientId | topic                                    || allowed
        OWN      | "master/fmc150/teltonika/$OWN/data"      || true
        OWN      | "master/fmc150/teltonika/$OWN/commands"  || false
        OWN      | "master/fmc150/teltonika/$OTHER/data"    || false
        OWN      | "master/fmc150/teltonika/$OTHER/commands"|| false
        OWN      | "master/$OWN/teltonika/$OTHER/data"      || false
        OWN      | "master/fmc150/TELTONIKA/$OWN/commands"  || false
        OWN      | "master/fmc150/teltonika/$OWN/data/x"    || false
        OWN      | "master/fmc150/teltonika/$OWN"           || false
        null     | "master/fmc150/teltonika/$OWN/data"      || false
        ""       | "master/fmc150/teltonika/$OWN/data"      || false
    }

    @Unroll
    def "subscribe by client #clientId to #topic is allowed: #allowed"() {
        expect:
        handler.checkCanSubscribe(connection(clientId), null, Topic.parse(topic)) == allowed

        where:
        clientId | topic                                    || allowed
        OWN      | "master/fmc150/teltonika/$OWN/commands"  || true
        OWN      | "master/fmc150/teltonika/$OWN/data"      || true
        OWN      | "master/fmc150/teltonika/$OTHER/commands"|| false
        OWN      | "master/fmc150/teltonika/$OTHER/data"    || false
        OWN      | "master/fmc150/teltonika/+/commands"     || false
        OWN      | "master/fmc150/teltonika/$OWN/other"     || false
        OWN      | "master/fmc150/teltonika/#"              || false
        null     | "master/fmc150/teltonika/$OWN/commands"  || false
    }

    @Unroll
    def "a device on its own topics with list #list is allowed: #allowed"() {
        given:
        useList(list as String[])

        expect:
        handler.checkCanPublish(connection(OWN), null, Topic.parse("master/fmc150/teltonika/$OWN/data")) == allowed
        handler.checkCanSubscribe(connection(OWN), null, Topic.parse("master/fmc150/teltonika/$OWN/commands")) == allowed

        where:
        list                 || allowed
        [OWN]                || true
        [OTHER, OWN]         || true
        [" $OWN "]           || true
        [null, OWN]          || true
        [OTHER]              || false
        [OWN.substring(1)]   || false
        [OWN + "0"]          || false
        [""]                 || false
        []                   || false
        null                 || false
    }

    def "no device is allowed while the configuration has no list"() {
        given:
        useList(null, false)

        expect:
        !handler.checkCanPublish(connection(OWN), null, Topic.parse("master/fmc150/teltonika/$OWN/data"))
        !handler.checkCanSubscribe(connection(OWN), null, Topic.parse("master/fmc150/teltonika/$OWN/commands"))
    }

    def "a listed device cannot use the topics of an unlisted one, nor the other way round"() {
        expect:
        !handler.checkCanPublish(connection(UNLISTED), null, Topic.parse("master/fmc150/teltonika/$UNLISTED/data"))
        !handler.checkCanPublish(connection(OWN), null, Topic.parse("master/fmc150/teltonika/$UNLISTED/data"))
        !handler.checkCanPublish(connection(UNLISTED), null, Topic.parse("master/fmc150/teltonika/$OWN/data"))
    }

    def "a missing connection is refused"() {
        expect:
        !handler.checkCanPublish(null, null, Topic.parse("master/fmc150/teltonika/$OWN/data"))
        !handler.checkCanSubscribe(null, null, Topic.parse("master/fmc150/teltonika/$OWN/commands"))
    }
}
