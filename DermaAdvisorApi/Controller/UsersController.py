import Extentions
from Model.Patient import Patient
from Model.Users import Users
from DBHandler import return_session
import DBHandler
from DBHandler import DBHandler
from flask import jsonify
from sqlalchemy.exc import SQLAlchemyError
from datetime import datetime


def sign_up_patient(name, email, password, gender, city):
    session = return_session()
    try:
        entity = Users(session=0, name=name, email=email, password=password, gender=gender, city=city, role='p')
        session.add(entity)
        session.commit()
        patient = Patient(user_id=entity.id)
        session.add(patient)
        session.commit()
        return {"response": "Patient Signup successful"}, 200
    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def login_user(email, password):
    session = return_session()
    try:
        user = session.query(Users).filter_by(email=email, password=password).first()
        if user:
            user.session = 1
            session.commit()
            return {"isValid": 1, "user_id": user.id, "user_role": user.role}, 200
        else:
            return {"isValid": 0}, 400
    except Exception as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def logout_user(user_id):
    session = return_session()
    try:
        user = session.query(Users).get(user_id)
        if user:
            user.session = 0
            session.commit()
            return {"response": "user logged out"}, 200
        else:
            return {"response": "user not found"}, 404
    except SQLAlchemyError as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def get_patient(user_id):
    session = return_session()
    try:
        patient_data = session.query(Users).filter_by(id=user_id).first()
        patient = {
            "id": patient_data.id,
            "name": patient_data.name,
            "contact": patient_data.contact,
            "dob": patient_data.dob.strftime('%Y/%m/%d') if patient_data.dob else None,
            "city": patient_data.city,
            "address": patient_data.address,
            "gender": patient_data.gender,
            "img_path": patient_data.img_path
        }
        return patient, 200
    except Exception as ex:
        return {"error": str(ex)}, 500
    finally:
        session.close()


async def update_patient(user_id, name, contact, dob, city, address, image_file):
    session = return_session()
    try:

        patient = session.query(Users).filter_by(id=user_id).first()

        if image_file and image_file.filename != '':
            img_path = await Extentions.save_image(file=image_file, role=patient.role, email=patient.email)
        else:
            img_path = None

        if patient:
            patient.name = name
            patient.contact = contact
            patient.dob = dob
            patient.city = city
            patient.address = address

            if img_path:
                patient.img_path = img_path

        session.commit()
        return "Patient updated successfully", 200
    except SQLAlchemyError as ex:
        session.rollback()
        return {"error": str(ex)}, 500
    finally:
        session.close()


def getAllAuth():
    session = return_session()
    try:
        session = DBHandler.return_session()
        entities = session.query(Users).all()
        auth_list = [{"email": entity.email, "password": entity.password, "role": entity.role} for entity in entities]
        return {"data": auth_list}, 200
    except Exception as ex:
        return {"error": str(ex)}, 500


def update_auth(email, password):
    session = return_session()
    try:
        auth = session.query(Users).get(email)
        if auth:
            auth.email = email
            auth.password = password
            session.commit()
            session.close()
            return {"message": "Authentication updated successfully"}, 200
        else:
            return {"error": "Authentication not found"}, 404
    except SQLAlchemyError as ex:
        session.rollback()
        session.close()
        return {"error": str(ex)}, 500
