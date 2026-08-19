import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

import java.util.*;

public class customschedulingsimulation {
    public static void main(String[] args) {
        try {
            int numUsers = 1;
            Calendar calendar = Calendar.getInstance();
            CloudSim.init(numUsers, calendar, false);

            Datacenter datacenter = createDatacenter("Datacenter_0");
            DatacenterBroker broker = createBroker();

            int numVMs = 5;
            int numCloudlets = 10;
            createVMsAndCloudlets(broker, numVMs, numCloudlets);

            CloudSim.startSimulation();

            List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();
            CloudSim.stopSimulation();

            printResults(finishedCloudlets);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Datacenter createDatacenter(String name) {
        List<Host> hostList = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            int mips = 1000;
            int ram = 2048;
            long storage = 1000000;
            int bw = 10000;

            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(0, new PeProvisionerSimple(mips)));

            hostList.add(new Host(i, new RamProvisionerSimple(ram), new BwProvisionerSimple(bw),
                    storage, peList, new VmSchedulerTimeShared(peList)));
        }

        String arch = "x86";
        String os = "Linux";
        String vmm = "xen";
        double time_zone = 10.0;
        double cost = 3.0;
        double costPerMem = 0.05;
        double costPerStorage = 0.001;
        double costPerBw = 0.0;

        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(arch, os, vmm, hostList, time_zone, cost, costPerMem, costPerStorage, costPerBw);
        Datacenter datacenter = null;
        try {
            datacenter = new Datacenter(name, characteristics, new VmAllocationPolicySimple(hostList), new LinkedList<Storage>(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return datacenter;
    }

    private static DatacenterBroker createBroker() {
        DatacenterBroker broker = null;
        try {
            broker = new DatacenterBroker("Broker");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return broker;
    }

    private static void createVMsAndCloudlets(DatacenterBroker broker, int numVMs, int numCloudlets) {
        List<Vm> vmList = new ArrayList<>();
        List<Cloudlet> cloudletList = new ArrayList<>();

        for (int i = 0; i < numVMs; i++) {
            int mips = 1000;
            int ram = 512;
            long size = 100000;
            int bw = 1000;
            int pesNumber = 1;

            Vm vm = new Vm(i, broker.getId(), mips, pesNumber, ram, bw, size, "xen", new CloudletSchedulerTimeShared());
            vmList.add(vm);
        }
        broker.submitVmList(vmList);

        for (int i = 0; i < numCloudlets; i++) {
            long length = 100000;
            int pesNumber = 1;
            long fileSize = 300;
            long outputSize = 300;
            UtilizationModel utilizationModel = new UtilizationModelFull();

            Cloudlet cloudlet = new Cloudlet(i, length, pesNumber, fileSize, outputSize, utilizationModel, utilizationModel, utilizationModel);
            cloudlet.setUserId(broker.getId());
            cloudletList.add(cloudlet);
        }
        broker.submitCloudletList(cloudletList);
        for (int i = 0; i < numCloudlets; i++) {
            broker.bindCloudletToVm(cloudletList.get(i).getCloudletId(), vmList.get(i % numVMs).getId());
        }
    }

    private static void printResults(List<Cloudlet> cloudlets) {
        for (Cloudlet cloudlet : cloudlets) {
            System.out.println("Cloudlet ID: " + cloudlet.getCloudletId() +
                    ", VM ID: " + cloudlet.getVmId() +
                    ", Status: " + cloudlet.getStatus() +
                    ", Start Time: " + cloudlet.getExecStartTime() +
                    ", Finish Time: " + cloudlet.getFinishTime());
        }
    }
}
