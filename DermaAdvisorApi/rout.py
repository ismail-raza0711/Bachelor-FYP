from flask import Flask, jsonify, request
import os
import socket
from Controller import UsersController, DoctorController, CaseController
from Controller import DiseaseController
from Controller import CaseRxController
import Extentions
from flask import send_from_directory
import PredictModel

app = Flask(__name__)
app.config['TIMEOUT'] = 60





########### PATIENT ##############
@app.route('/hello', methods=['GET'])
def hello():
    return {
        "message": 'Hellow World'
    }


@app.route('/images/<path:filepath>', methods=['GET'])
def get_img(filepath):
    directory, filename = os.path.split(filepath)
    return send_from_directory(directory, filename)


@app.route('/app/signup', methods=['POST'])
def signup_patient():
    try:
        name = request.form.get('name')
        email = request.form.get('email')
        password = request.form.get('password')
        gender = request.form.get('gender')
        city = request.form.get('city')

        if Extentions.email_exists(email=email):
            return {"message": "Email already exists"}, 400

        response, status = UsersController.sign_up_patient(name, email, password, gender, city)
        return response, status
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/login', methods=['PUT'])
def app_login():
    try:
        email = request.form.get('email')
        password = request.form.get('password')
        response, status = UsersController.login_user(email, password)
        return response, status
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/logout/<int:user_id>', methods=['PUT'])
def logoutUser(user_id):
    try:
        response, status = UsersController.logout_user(user_id)
        return response, status
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/app/patient/setCase', methods=['POST'])
async def setCase():
    try:
        user_id = request.form.get('user_id')
        image = request.files['img']
        response, status = await CaseController.set_case(user_id=user_id, image=image)
        return response, status
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/patient/getPrediction', methods=['GET'])
async def predict():
    try:
        image = request.files['img']
        result, conf = await PredictModel.predict_model(image)
        return result, 200
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/patient/getPatientCases/<int:user_id>', methods=['GET'])
def getPatientCases(user_id):
    try:
        response, status = CaseController.get_cases(user_id)
        if status == 200:
            return jsonify(response), status
        else:
            return jsonify({"message": response}), status
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/app/patient/getPatient/<int:user_id>', methods=['GET'])
def getPatient(user_id):
    try:
        response, status = UsersController.get_patient(user_id)
        return response, status
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/app/patient/updatePatientProfile', methods=['PUT'])
async def updatePatientProfile():
    try:
        user_id = request.form.get('user_id')
        name = request.form.get('name')
        contact = request.form.get('contact')
        dob = request.form.get('dob')
        city = request.form.get('city')
        address = request.form.get('address')

        image_file = request.files['img']

        response, status = await UsersController.update_patient(user_id=user_id, name=name, contact=contact, dob=dob,
                                                                city=city, address=address, image_file=image_file)
        return response, status
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/app/patient/getDiseaseDetail/<int:disease_id>', methods=['GET'])
def getDiseaseDetail(disease_id):
    try:
        response = DiseaseController.get_disease_details(disease_id=disease_id)
        return jsonify(response)
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/app/patient/chatWithDoctor', methods=['POST'])
def chatWithDoctor():
    try:
        k = 0
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/app/doctor/getonlinedocs', methods=['GET'])
def getOnlineDocs():
    try:
        response, statuscode = DoctorController.get_online_docs()
        return jsonify(response), statuscode
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/doctor/requestdoc', methods=['PUT'])
def requestDoc():
    try:
        did = request.form.get('did')
        caseID = request.form.get('caseID')
        response, statuscode = DoctorController.request_doc(did=did, caseID=caseID)
        return jsonify(response), statuscode
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/doctor/assigncase', methods=['PUT'])
def assignCase():
    try:
        cid = request.form.get('cid')
        response, statuscode = DoctorController.assigg_case_doc(cid)
        return jsonify(response), statuscode
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/doctor/prescribe', methods=['POST'])
def prescribeCase():
    try:
        cid = request.form.get('cid')
        appointment = request.form.get('nextAppointment')
        observation = request.form.get('observation')
        drugs = request.form.get('drugs')
        response, status = CaseRxController.prescribeCase(cid,appointment, observation, drugs)
        return response, status

    except Exception as ex:
        return {"error": str(ex)}, 500





@app.route('/app/doctor/getprescription', methods=['GET'])
def getPrescription():
    try:
        cid = request.args.get('cid')
        response, status = CaseRxController.get_prescription(cid)
        return response, status

    except Exception as ex:
        return {"error": str(ex)}, 500


##### ADMIN #######
@app.route('/admin/getAllDoctor', methods=['GET'])
def getAllDoctor():
    try:
        response, status = DoctorController.get_all_doctor()

        return response, status

    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/admin/addDoctor', methods=['POST'])
async def addDoctor():
    try:
        name = request.form.get('name')
        email = request.form.get('email')
        password = request.form.get('password')
        if Extentions.email_exists(email=email):
            return "Email already exists", 400
        gender = request.form.get('gender')
        contact = request.form.get('contact')
        dob = request.form.get('dob')
        city = request.form.get('city')
        address = request.form.get('address')
        specialization = request.form.get('specialization')
        experience = request.form.get('experience')
        image_file = request.files['img']

        response, status = await DoctorController.add_doctor(name=name, email=email, password=password, gender=gender,
                                                             dob=dob, contact=contact,
                                                             city=city, address=address,
                                                             img_file=image_file,
                                                             specialization=specialization,
                                                             experience=experience)
        return response, status
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/admin/updateDoctor', methods=['PUT'])
async def updateDoctor():
    try:
        uid = request.form.get('user_id')
        name = request.form.get('name')
        email = request.form.get('email')
        password = request.form.get('password')
        gender = request.form.get('gender')
        contact = request.form.get('contact')
        dob = request.form.get('dob')
        city = request.form.get('city')
        address = request.form.get('address')
        specialization = request.form.get('specialization')
        experience = request.form.get('experience')
        image_file = request.files['img']

        response, status = await DoctorController.update_doctor(user_id=uid, name=name,
                                                                email=email, password=password,
                                                                gender=gender, contact=contact,
                                                                dob=dob, city=city, address=address,
                                                                specialization=specialization,
                                                                experience=experience, img_file=image_file
                                                                )

        return response, status
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/admin/getDoctor/<int:user_id>', methods=['GET'])
def getDoctor(user_id):
    try:
        response = DoctorController.get_doctor(user_id)
        return jsonify(response)
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


###############################################################################

############# DOCTOR ##################

@app.route('/app/doctor/getunratedcases', methods=['GET'])
def getUnratedCases():
    try:
        response, status = CaseController.get_unrated_cases()
        return response, status
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/doctor/ratecase', methods=['PUT'])
def rateCases():
    try:
        caseID = request.form.get('caseID')
        rating = request.form.get('rating')
        disease = request.form.get('disease')
        observation = request.form.get('observation')

        response, status = CaseController.rate_case(caseID, rating, disease, observation)
        return response, status
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/doctor/getOnlineStatus', methods=['GET'])
def getOnlineStatus():
    try:
        userID = request.args.get('uid')
        response, statuscode = DoctorController.get_online_status(userID)
        return response, statuscode
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/doctor/changeOnlineStatus', methods=['PUT'])
def changeOnlineStatus():
    try:
        userID = request.form.get('uid')
        status = request.form.get('status')
        response = DoctorController.change_online_status(userId=userID, status=status)
        return jsonify(response), 200
    except Exception as ex:
        return {"error": str(ex)}, 500


@app.route('/app/doctor/getprescriptioncases', methods=['GET'])
def getDocsCases():
    try:
        uid = request.args.get('uid')
        response, statuscode = CaseController.get_docs_cases(uid)
        return jsonify(response), statuscode
    except Exception as ex:
        return {"error": str(ex)}, 500


#############################################################################

@app.route('/addUser', methods=['POST'])
async def addUser():
    try:
        data = request.form
        email = data.get('email')
        password = data.get('password')
        role = data.get('role')
        user_id, status_code = await UsersController.add_user(email, password, role)
        return jsonify(user_id["user_id"]), status_code
    except Exception as ex:
        return jsonify({"error": str(ex)}), 500


@app.route('/getAllAuth', methods=['GET'])
def getAllAuth():
    response = UsersController.getAllAuth()
    return jsonify(response)


if __name__ == '__main__':
    socket.setdefaulttimeout(20)  # seconds
    app.run(host='0.0.0.0', port=5000, debug=True)
