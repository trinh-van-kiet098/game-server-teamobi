package real;

public class Eff_Hoang_Loan extends EffectManager {
	public Eff_Hoang_Loan(){
		
	}
	@Override
	public void update(LiveActor ac) {
		ac.MoveByHoangLoan();
	}
}
