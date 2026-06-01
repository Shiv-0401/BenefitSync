function PlanOption({ plan, selected, onSelect }) {
  return (
    <label className={`plan-option ${selected ? 'selected' : ''}`}>
      <input
        type="radio"
        name={plan.type}
        checked={selected}
        onChange={() => onSelect(plan.id)}
      />
      <span className="plan-option-body">
        <span className="d-flex justify-content-between gap-3">
          <strong>{plan.name}</strong>
          <span className="plan-price">${Number(plan.monthlyCost).toFixed(2)}</span>
        </span>
        <span className="plan-coverage">{plan.coverageLevel}</span>
        <span className="plan-description">{plan.description}</span>
      </span>
    </label>
  );
}

export default PlanOption;
