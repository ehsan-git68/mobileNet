package ir.gict.payeshapp.dataModels;

public class VillagesListModel {
    private final String villageMainKey;
    private final String villageCode;
    private final String villageName;
    private final String villageCity;

    public VillagesListModel(String villageMainKey, String villageCode,
                              String villageName ,String villageCity
                             )
    {
        this.villageMainKey = villageMainKey;
        this.villageCode = villageCode;
        this.villageName = villageName;
        this.villageCity = villageCity;
    }

    public String getVillageMainKey() { return villageMainKey;}
    public String getVillageCode() {return villageCode;}
    public String getVillageName() {return villageName;}
    public String getVillageCity() {return villageCity;}

}
