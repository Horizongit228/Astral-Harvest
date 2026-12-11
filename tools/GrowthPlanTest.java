import dev.astralharvest.GrowthPlan;
import java.util.*;
public class GrowthPlanTest {
    public static void main(String[] args) {
        for(var kind:GrowthPlan.Kind.values()) {
            var all=GrowthPlan.cells(kind); var coordinates=new HashSet<String>();
            for(var c:all) {
                if(c.y()<1||c.y()>5||c.stage()<1||c.stage()>3)throw new AssertionError(c);
                if(!coordinates.add(c.x()+","+c.y()+","+c.z()))throw new AssertionError("Duplicate "+c);
            }
            for(int i=1;i<=3;i++)if(GrowthPlan.stage(kind,i).isEmpty())throw new AssertionError("Empty stage");
            if(all.stream().noneMatch(c->c.part()==GrowthPlan.Part.FRUIT&&c.stage()==3))throw new AssertionError("No mature fruit");
            System.out.printf("%s: %d harvestable cells; stages %d / %d / %d%n",kind,all.size(),GrowthPlan.stage(kind,1).size(),GrowthPlan.stage(kind,2).size(),GrowthPlan.stage(kind,3).size());
        }
    }
}
