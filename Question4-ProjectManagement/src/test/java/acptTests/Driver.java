package acptTests;

import acptTests.auxiliary.DBData;
import bridgeProject.BridgeProject;
import bridgeProject.BridgeProxy;
import bridgeProject.RealProjectBridge;
import java.util.HashMap;
import java.util.Map;

public abstract class Driver {

    public static BridgeProject getBridge() {
        Map<String, String> studentIds = new HashMap<>();

        for (int i = 0; i < DBData.students.length; i++) {
            String id = i < DBData.studentIDs.length
                    ? DBData.studentIDs[i]
                    : String.valueOf(900000000 + i);

            studentIds.put(DBData.students[i][0], id);
        }

        RealProjectBridge real = new RealProjectBridge(studentIds);

        return new FixtureBridgeProxy(real);
    }

    public static boolean approveProjectForTest(
            BridgeProject bridge, int projectId) {

        if (bridge instanceof FixtureBridgeProxy proxy) {
            return proxy.real.approveProjectForTest(projectId);
        }

        return false;
    }

    private static class FixtureBridgeProxy extends BridgeProxy {

        private final RealProjectBridge real;

        FixtureBridgeProxy(RealProjectBridge real) {
            this.real = real;
            setRealBridge(real);
        }
    }
}