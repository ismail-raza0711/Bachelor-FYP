from Model.CaseRx import CaseRX
from Model.Case import Case
from Model.Doctor import Doctor
from Model.Disease import Disease
from DBHandler import return_session


# def prescribeCase(cid, observation, drugs):
#     session = return_session()
#     try:
#
#         entity = CaseRX(observation=observation, drugs=drugs if drugs else None)
#         session.add(entity)
#         # session.commit()
#
#         case = session.query(Case).filter_by(id=cid).first()
#         case.rx_id = entity.id
#         case.is_prescribed = 1
#         # session.commit()
#
#         doc = session.query(Doctor).filter_by(id=case.doctor_id).first()
#         doc.cases -= 1
#         session.commit()
#
#         return "sucess", 200
#
#     except Exception as ex:
#         session.rollback()
#         return {"error": str(ex)}, 500
#     finally:
#         session.close()

def prescribeCase(cid, appointment, observation, drugs):
    session = return_session()
    try:
        case_rx = session.query(CaseRX).filter_by(cid=cid).all()

        entity = CaseRX(cid=cid, rx_order=len(case_rx), observation=observation, drugs=drugs if drugs else None,
                        next_appointment=appointment, is_reviewed=0)
        session.add(entity)
        # session.commit()

        case = session.query(Case).filter_by(id=cid).first()
        case.rx_id = entity.cid
        case.is_prescribed = 1
        # session.commit()

        doc = session.query(Doctor).filter_by(id=case.doctor_id).first()
        doc.cases -= 1
        session.commit()

        return "sucess", 200

    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


# def get_prescription(cid):
#     session = return_session()
#     try:
#         case = session.query(Case).filter_by(id=cid).first()
#         prc_id = case.rx_id
#         disease_id = case.disease_id
#
#         disease = session.query(Disease).filter_by(id=disease_id).first()
#
#         prescription = session.query(CaseRX).filter_by(id=prc_id).first()
#         return {
#             "id": prescription.id,
#             "observation": prescription.observation,
#             "drugs": prescription.drugs,
#             "disease_name": disease.name
#         }, 200
#     except Exception as ex:
#         session.rollback()
#         return {"error": str(ex)}, 500
#     finally:
#         session.close()


def get_prescription(cid):
    session = return_session()
    try:
        case = session.query(Case).filter_by(id=cid).first()
        prc_id = case.rx_id
        disease_id = case.disease_id

        disease = session.query(Disease).filter_by(id=disease_id).first()

        prescription = session.query(CaseRX).filter_by(cid=prc_id).first()
        return {
            "id": prescription.id,
            "cid": prescription.cid,
            "rx_order": prescription.rx_order,
            "observation": prescription.observation,
            "drugs": prescription.drugs,
            "disease_name": disease.name,
            "next_appointment": prescription.next_appointment,
            "is_reviewed": prescription.is_reviewed
        }, 200
    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()
