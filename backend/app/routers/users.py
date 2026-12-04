from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from app.database import get_db
from app.models.user import User
from app.schemas.auth import UserOut, CandidateProfileOut, CandidateProfileUpdate, EmployerProfileOut
from app.core.deps import get_current_user

router = APIRouter(prefix="/users", tags=["Users"])


def _build_user_out(user: User) -> UserOut:
    """Serialize a User ORM instance into UserOut."""
    candidate_out = None
    if user.candidate_profile:
        candidate_out = CandidateProfileOut.model_validate(user.candidate_profile)

    employer_out = None
    if user.employer_profile:
        emp = user.employer_profile
        company_name = emp.company.name if emp.company else None
        employer_out = EmployerProfileOut(
            id=emp.id,
            full_name=emp.full_name,
            designation=emp.designation,
            contact_email=emp.contact_email,
            company_id=emp.company_id,
            company_name=company_name
        )

    return UserOut(
        id=user.id,
        email=user.email,
        role=user.role,
        is_active=user.is_active,
        is_verified=user.is_verified,
        candidate_profile=candidate_out,
        employer_profile=employer_out
    )


@router.get("/me", response_model=UserOut)
def get_current_user_profile(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    """Retrieve the current logged-in user details and profile."""
    return _build_user_out(current_user)


@router.put("/me", response_model=UserOut)
def update_my_profile(
    profile_in: CandidateProfileUpdate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    """Update the logged-in candidate's profile (job role, skills, experience, location, etc.)."""
    if not current_user.candidate_profile:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Candidate profile not found for this account."
        )

    cand = current_user.candidate_profile
    if profile_in.full_name is not None:
        cand.full_name = profile_in.full_name.strip()
    if profile_in.headline is not None:
        cand.headline = profile_in.headline.strip() or None
    if profile_in.skills is not None:
        cand.skills = profile_in.skills.strip() or None
    if profile_in.years_of_experience is not None:
        cand.years_of_experience = profile_in.years_of_experience
    if profile_in.location is not None:
        cand.location = profile_in.location.strip() or None
    if profile_in.phone is not None:
        cand.phone = profile_in.phone.strip() or None
    if profile_in.education_level is not None:
        cand.education_level = profile_in.education_level.strip() or None
    if profile_in.summary is not None:
        cand.summary = profile_in.summary.strip() or None

    db.commit()
    db.refresh(current_user)
    return _build_user_out(current_user)

@router.delete("/me", status_code=status.HTTP_200_OK)
def delete_my_account(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    """
    Google Play Compliance: Self-service account and personal data deletion.
    Cascades and deletes user profile, applications, and uploaded data.
    """
    db.delete(current_user)
    db.commit()
    return {"message": "Account and associated personal data deleted successfully."}
