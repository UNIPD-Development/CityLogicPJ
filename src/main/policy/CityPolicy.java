package policy;

//CityPolicy interface.

public interface CityPolicy {


    double applyPollutionEffect(double basePollution);


    double applyIncomeEffect(double baseIncome);


    //return the human-readable name of this policy for save and (ui?)
    String getName();
}
