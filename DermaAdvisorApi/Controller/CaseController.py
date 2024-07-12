from sqlalchemy import null, asc
from datetime import datetime
from Model.Doctor import Doctor
from Model.Users import Users
from Model.Disease import Disease
from Model.Case import Case
from Model.Patient import Patient
from DBHandler import return_session
import DBHandler
from flask import jsonify
from sqlalchemy.orm import exc
from sqlalchemy.exc import SQLAlchemyError
from Controller import UsersController
import Extentions
from sqlalchemy import desc
import PredictModel
import asyncio



def get_cases(user_id):
    session = return_session()
    try:
        row = session.query(Patient).filter_by(user_id=user_id).first()
        if row is None:
            return "User not found", 404
        patient_id = row.id
        cases = session.query(Case).filter_by(patient_id=patient_id).order_by(desc(Case.date_time)).all()

        if cases:
            case_data = {}
            for index, value in enumerate(cases):
                disease = session.query(Disease).filter_by(id=value.disease_id).first()
                disease_img = Extentions.get_image(value.img_path)
                if disease_img:
                    data = {
                        'id': value.id,
                        'patient_id': value.patient_id,
                        'doctor_id': value.doctor_id,
                        'disease_id': value.disease_id,
                        'confidence': value.confidence,
                        'is_prescribed': value.is_prescribed,
                        'is_rated': value.is_rated,
                        'app_response': value.app_response,
                        'rx_id': value.rx_id,
                        'date_time': value.date_time.strftime("%a, %d %B %Y %I:%M %p"),
                        'disease_image_path': value.img_path,
                        'disease_name': disease.name,
                        'disease_description': disease.description,
                        'disease_causes': disease.causes,
                        'disease_cure': disease.cure
                    }
                else:
                    data = {
                        'id': value.id,
                        'patient_id': value.patient_id,
                        'doctor_id': value.doctor_id,
                        'disease_id': value.disease_id,
                        'confidence': value.confidence,
                        'is_prescribed': value.is_prescribed,
                        'is_rated': value.is_rated,
                        'app_response': value.app_response,
                        'rx_id': value.rx_id,
                        'date_time': value.date_time.strftime("%a, %d %B %Y %I:%M %p"),
                        'disease_image': None,
                        'disease_name': disease.name,
                        'disease_description': disease.description,
                        'disease_causes': disease.causes,
                        'disease_cure': disease.cure
                    }
                case_data[index] = data

            return case_data, 200
        else:
            return "No case found", 404
    except Exception as ex:
        return {"error": str(ex)}, 500
    finally:
        session.close()


async def set_case(user_id, image):
    session = return_session()
    try:
        user = session.query(Users).filter_by(id=user_id).first()
        if image:
            img_path = await Extentions.save_image(file=image, role=user.role, email=user.email)
            disease_name, confidence = await PredictModel.predict_model(img_path)
        else:
            img_path = None
            disease_name = 'Nothing'
            confidence = '0%'

        disease = session.query(Disease).filter_by(name=disease_name).first()

        row = session.query(Patient).filter_by(user_id=user_id).first()

        # disease_img = Extentions.get_image(img_path)

        if not row:
            return "User not found", 404

        patient_id = row.id
        current_datetime = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        entity = Case(patient_id=patient_id, disease_id=disease.id, confidence=confidence, is_prescribed=0, is_rated=0,
                      date_time=current_datetime, img_path=img_path)
        session.add(entity)
        session.commit()

        return {
            "id": entity.id,
            "patient_id": entity.patient_id,
            "doctor_id": entity.doctor_id,
            "disease_id": entity.disease_id,
            "confidence": entity.confidence,
            "is_prescribed": entity.is_prescribed,
            "is_rated": entity.is_rated,
            "date_time": entity.date_time if entity.date_time else None,
            'disease_image_path': entity.img_path,
            'disease_name': disease.name,
            'disease_description': disease.description,
            'disease_causes': disease.causes,
            'disease_cure': disease.cure
        }, 200
    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def get_unrated_cases():
    session = return_session()
    try:
        cases = session.query(Case).filter_by(is_rated=0).all()
        if cases is None:
            return "No Case Found", 404
        else:
            case_data = {}
            for index, value in enumerate(cases):
                disease = session.query(Disease).filter_by(id=value.disease_id).first()
                data = {
                    'id': value.id,
                    'disease_id': value.disease_id,
                    'date_time': value.date_time.strftime("%a, %d %B %Y %I:%M %p") if value.date_time else None,
                    'disease_image_path': value.img_path,
                    "is_prescribed": value.is_prescribed,
                    'confidence': value.confidence,
                    'disease_name': disease.name,
                    'disease_description': disease.description,
                    'disease_causes': disease.causes,
                    'disease_cure': disease.cure
                }
                case_data[index] = data

            return case_data, 200

    except Exception as ex:
        return {"error": str(ex)}, 500
    finally:
        session.close()


def rate_case(caseID, rating, disease, observation):
    session = return_session()
    try:
        print(rating)
        case = session.query(Case).filter_by(id=caseID).first()
        if case:
            case.is_rated = 1
            case.rating = rating
            case.rate_disease = disease if disease else None
            case.rate_observation = observation if observation else None

        session.commit()
        return "Rated", 200

    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def find_doctor(case_id):
    session = return_session()
    try:
        doctors = session.query(Doctor)
    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def get_docs_cases(uid):
    session = return_session()
    try:
        doc = session.query(Doctor).filter_by(user_id=uid).first()
        # cases = session.query(Case).filter_by(doctor_id=doc.id).all()
        # Query the Case objects filtered by doctor_id and order by is_prescribed in ascending order
        cases = session.query(Case).filter_by(doctor_id=doc.id).order_by(desc(Case.is_prescribed)).all()
        if cases:
            case_data = {}
            for index, value in enumerate(cases):
                disease = session.query(Disease).filter_by(id=value.disease_id).first()
                disease_img = Extentions.get_image(value.img_path)
                data = {
                    'id': value.id,
                    'patient_id': value.patient_id,
                    'doctor_id': value.doctor_id,
                    'disease_id': value.disease_id,
                    'confidence': value.confidence,
                    'is_prescribed': value.is_prescribed,
                    'is_rated': value.is_rated,
                    'app_response': value.app_response,
                    'rx_id': value.rx_id,
                    'date_time': value.date_time.strftime("%a, %d %B %Y %I:%M %p"),
                    'disease_image_path': value.img_path if disease_img else None,
                    'disease_name': disease.name,
                    'disease_description': disease.description,
                    'disease_causes': disease.causes,
                    'disease_cure': disease.cure
                }
                case_data[index] = data

            return case_data, 200
        else:
            return "No cases found", 404

    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()
